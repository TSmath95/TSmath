package com.tsmath.app.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tsmath.app.R
import com.tsmath.app.data.model.UserRole

private const val MIN_PW_LENGTH = 6

/** 이메일 형식 검사 */
fun isValidEmail(text: String): Boolean =
    android.util.Patterns.EMAIL_ADDRESS.matcher(text.trim()).matches()

/** 비밀번호: 6글자 이상 */
fun isValidPassword(text: String): Boolean = text.length >= MIN_PW_LENGTH

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onLoginPending: (message: String) -> Unit,
    onLoginError: (message: String) -> Unit,
    onSignupSuccess: (message: String) -> Unit,
    onSignupError: (message: String) -> Unit,
    onLogin: (email: String, password: String, onResult: (Result<Unit>) -> Unit) -> Unit,
    onSignup: (email: String, password: String, name: String, role: UserRole, school: String, grade: Int, childrenNames: String, onResult: (Result<Unit>) -> Unit) -> Unit,
    getRememberedEmail: () -> String?,
    onRememberEmailSubmit: (remember: Boolean, email: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf(getRememberedEmail() ?: "") }
    var password by remember { mutableStateOf("") }
    var rememberEmailChecked by remember { mutableStateOf(getRememberedEmail() != null) }
    var signupEmail by remember { mutableStateOf("") }
    var signupPassword by remember { mutableStateOf("") }
    var signupPasswordConfirm by remember { mutableStateOf("") }
    var signupName by remember { mutableStateOf("") }
    var signupRole by remember { mutableStateOf(UserRole.Student) }
    var signupSchool by remember { mutableStateOf("") }
    var signupGrade by remember { mutableStateOf("") }
    var signupChildrenNames by remember { mutableStateOf("") }
    var isSignupMode by remember { mutableStateOf(false) }
    var showValidationErrorDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    val signupEmailValid = isValidEmail(signupEmail)
    val signupPwValid = isValidPassword(signupPassword)
    val signupPwMatch = signupPassword == signupPasswordConfirm
    val signupButtonEnabled = signupEmailValid && signupPwValid && signupPwMatch && signupName.trim().isNotEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.app_logo),
            contentDescription = "천안수학과외 TS 로고",
            modifier = Modifier
                .fillMaxWidth()
                .size(width = 200.dp, height = 120.dp)
                .padding(bottom = 8.dp),
            contentScale = ContentScale.Fit
        )
        Text(
            text = if (isSignupMode) "학생/학부모 가입" else "로그인",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))

        if (!isSignupMode) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("이메일") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("비밀번호") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = rememberEmailChecked,
                            onCheckedChange = {
                                rememberEmailChecked = it
                                onRememberEmailSubmit(it, email)
                            }
                        )
                        Text(
                            text = "이메일 기억하기",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = {
                            onLogin(email, password) { result ->
                                result.fold(
                                    onSuccess = {
                                        onRememberEmailSubmit(rememberEmailChecked, email)
                                        onLoginSuccess()
                                    },
                                    onFailure = { e ->
                                        val msg = e.message ?: "로그인 실패"
                                        if (msg.contains("승인 대기")) onLoginPending(msg) else onLoginError(msg)
                                    }
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("로그인", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "학생 또는 학부모로 가입하세요. 관리자 권한은 이 화면에서 생성할 수 없습니다.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = signupRole == UserRole.Student,
                            onClick = { signupRole = UserRole.Student }
                        )
                        Text("학생", modifier = Modifier.padding(start = 8.dp), style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.size(16.dp))
                        RadioButton(
                            selected = signupRole == UserRole.Parent,
                            onClick = { signupRole = UserRole.Parent }
                        )
                        Text("학부모", modifier = Modifier.padding(start = 8.dp), style = MaterialTheme.typography.bodyMedium)
                    }
                    OutlinedTextField(
                        value = signupEmail,
                        onValueChange = { signupEmail = it },
                        label = { Text("이메일") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = signupEmail.isNotEmpty() && !signupEmailValid,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = signupPassword,
                        onValueChange = { signupPassword = it },
                        label = { Text("비밀번호 (6자 이상)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        isError = signupPassword.isNotEmpty() && !signupPwValid,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = signupPasswordConfirm,
                        onValueChange = { signupPasswordConfirm = it },
                        label = { Text("비밀번호 확인") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        isError = signupPasswordConfirm.isNotEmpty() && !signupPwMatch,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = signupName,
                        onValueChange = { signupName = it },
                        label = { Text("이름") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    if (signupRole == UserRole.Student) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = signupSchool,
                            onValueChange = { signupSchool = it },
                            label = { Text("학교 (선택)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                focusedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = signupGrade,
                            onValueChange = { signupGrade = it },
                            label = { Text("학년 (1~12, 선택)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                focusedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                    if (signupRole == UserRole.Parent) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = signupChildrenNames,
                            onValueChange = { signupChildrenNames = it },
                            label = { Text("자녀 이름 (쉼표 구분, 선택)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                focusedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    TextButton(
                        onClick = {
                            if (!signupEmailValid || !signupPwValid) {
                                showValidationErrorDialog = true
                                return@TextButton
                            }
                            if (signupPassword != signupPasswordConfirm) {
                                onSignupError("비밀번호가 일치하지 않습니다.")
                                return@TextButton
                            }
                            val grade = signupGrade.toIntOrNull() ?: 0
                            onSignup(signupEmail, signupPassword, signupName, signupRole, signupSchool, grade, signupChildrenNames) { result ->
                                result.fold(
                                    onSuccess = { onSignupSuccess("가입이 완료되었습니다. 관리자 승인 후 로그인해 주세요.") },
                                    onFailure = { e -> onSignupError(e.message ?: "가입 실패") }
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = signupButtonEnabled
                    ) {
                        Text("가입하기", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        if (showValidationErrorDialog) {
            AlertDialog(
                onDismissRequest = { showValidationErrorDialog = false },
                title = {
                    Text(
                        "이메일과 비밀번호를 확인하세요",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                text = {
                    Text(
                        "이메일 형식이 올바른지, 비밀번호가 6자 이상인지 확인해 주세요.",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showValidationErrorDialog = false }) {
                        Text("확인", color = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row {
            TextButton(onClick = { isSignupMode = !isSignupMode }) {
                Text(
                    text = if (isSignupMode) "로그인 화면으로" else "학생/학부모 가입",
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
