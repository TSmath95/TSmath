const functions = require("firebase-functions");
const admin = require("firebase-admin");

admin.initializeApp();

const COLL_USERS = "users";
const COLL_NOTIFICATION_REQUESTS = "notificationRequests";

/**
 * notificationRequests 컬렉션에 새 문서가 추가되면
 * Firestore Users 컬렉션에서 targetUserIds별 fcmToken을 직접 조회 후 FCM 전송
 */
exports.sendNotificationOnRequest = functions.firestore
    .document(`${COLL_NOTIFICATION_REQUESTS}/{docId}`)
    .onCreate(async (snap, context) => {
      const data = snap.data();
      const targetUserIds = data.targetUserIds || [];
      const title = data.title || "TSmath 알림";
      const body = data.body || "";

      console.log("[TSmath] 알림 요청 수신 targetUserIds=", targetUserIds, "title=", title);

      if (targetUserIds.length === 0) {
        console.warn("[TSmath] targetUserIds 비어있음, 스킵");
        return null;
      }

      const db = admin.firestore();
      const tokens = [];
      const tokenToUserId = {};

      for (const userId of targetUserIds) {
        try {
          const userDoc = await db.collection(COLL_USERS).doc(userId).get();
          if (!userDoc.exists) {
            console.warn("[TSmath] userId=" + userId + " 문서 없음, 스킵");
            continue;
          }
          const data = userDoc.data();
          const token = (data && "fcmToken" in data) ? (data.fcmToken || null) : null;
          if (token && typeof token === "string" && token.length > 0) {
            tokens.push(token);
            tokenToUserId[token] = userId;
            console.log("[FCM_TEST] Target Token userId=" + userId + " token=" +
                (token.substring(0, 20) + "...(생략)"));
          } else {
            console.warn("[TSmath] userId=" + userId + " fcmToken 필드 없음 또는 빈값, 전송 스킵");
          }
        } catch (e) {
          console.error("[TSmath] userId=" + userId + " 조회 실패", e);
        }
      }

      if (tokens.length === 0) {
        console.error("[TSmath] 유효한 fcmToken 없음. targetUserIds=", targetUserIds);
        return null;
      }

      // 토큰 길이 검사: 150자 미만은 비정상, 전송 전 경고
      tokens.forEach((token, idx) => {
        if (token.length < 150) {
          const targetId = tokenToUserId[token] || "?";
          console.warn("[TSmath] [토큰 짧음] Target ID=" + targetId + " idx=" + idx +
              " token길이=" + token.length + " (150자 미만, 전송 실패 가능)");
        }
      });

      console.log("[TSmath] 유효 토큰 " + tokens.length + "개, userIds=" +
          tokens.map((t) => tokenToUserId[t]).join(", "));

      // [전송 직전 로그] Target ID, Target Token, Message Content
      tokens.forEach((token, idx) => {
        const targetId = tokenToUserId[token] || "?";
        const tokenPreview = token.substring(0, 40) + "...(길이 " + token.length + ")";
        console.log("[FCM_TEST] [전송 직전] idx=" + idx + " Target ID=" + targetId +
            " Token=" + tokenPreview + " | Title=" + title + " | Body=" + body);
      });

      const message = {
        notification: { title, body },
        android: { priority: "high" },
        tokens,
      };

      try {
        const response = await admin.messaging().sendEachForMulticast(message);

        // [서버 응답 상세] 성공/실패 여부 및 에러 코드
        console.log("[TSmath] [서버 응답] successCount=" + response.successCount +
            " failureCount=" + response.failureCount + " total=" + tokens.length);
        response.responses.forEach((r, i) => {
          const targetId = tokenToUserId[tokens[i]] || "?";
          const tokenLen = (tokens[i] || "").length;
          if (r.success) {
            console.log("[TSmath] [응답 " + i + "] Target ID=" + targetId + " 성공 token길이=" + tokenLen);
          } else {
            const err = r.error || {};
            console.error("[TSmath] [응답 " + i + "] Target ID=" + targetId + " 실패 token길이=" + tokenLen +
                " code=" + (err.code || "?") + " message=" + (err.message || "?") +
                " err=" + JSON.stringify(err));
          }
        });
        return response;
      } catch (err) {
        console.error("[TSmath] FCM send error 전체:", err);
        console.error("[TSmath] FCM send error message:", err && err.message);
        console.error("[TSmath] FCM send error code:", err && err.code);
        if (err && err.stack) console.error("[TSmath] FCM send error stack:", err.stack);
        throw err;
      }
    });
