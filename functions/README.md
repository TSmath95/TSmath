# TSmath Cloud Functions

푸시 알림을 수신자 기기로 전송하는 Firebase Cloud Functions입니다.

## 배포 방법

1. Firebase CLI 설치: `npm install -g firebase-tools`
2. 로그인: `firebase login`
3. `.firebaserc`의 `YOUR_PROJECT_ID`를 실제 Firebase 프로젝트 ID로 변경
4. 의존성 설치: `cd functions && npm install`
5. 배포: `firebase deploy --only functions`

## 동작

- `notificationRequests` 컬렉션에 새 문서가 추가되면 트리거됩니다.
- 문서의 `targetUserIds`에 해당하는 사용자의 `fcmToken`을 `users` 컬렉션에서 조회해 FCM으로 전송합니다.
