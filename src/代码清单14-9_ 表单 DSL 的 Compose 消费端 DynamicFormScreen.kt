package com.example.formdsl

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// 校验结果的统一出口：通过返回 null，不通过给一句人话
private fun validate(spec: FieldSpec, raw: String): String? {
    if (raw.isBlank()) {
        return if (spec.required) "${spec.name}为必填项" else null
    }
    if (spec.kind == FieldKind.NUMBER) {
        val parsed = raw.toIntOrNull() ?: return "${spec.name}须是整数"
        for (constraint in spec.constraints) {
            if (constraint is Constraint.Range &&
                (parsed < constraint.min || parsed > constraint.max)
            ) {
                return "${spec.name}须在 ${constraint.min}~${constraint.max} 之间"
            }
        }
    } else {
        for (constraint in spec.constraints) {
            if (constraint is Constraint.MinLength && raw.length < constraint.min) {
                return "${spec.name}至少 ${constraint.min} 个字符"
            }
        }
    }
    return null
}

@Composable
fun DynamicFormScreen(form: FormSpec, modifier: Modifier = Modifier) {
    // values：每个字段一格原始输入，键为字段名，统一以字符串进出
    val values = remember(form.id) { mutableStateMapOf<String, String>() }
    // errors：提交后写入、修改后清除的错误表，同样是状态
    val errors = remember(form.id) { mutableStateMapOf<String, String>() }
    var submitted by remember(form.id) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "表单：${form.id}", style = MaterialTheme.typography.headlineMedium)
        for (spec in form.fields) {
            val raw = values[spec.name] ?: ""
            OutlinedTextField(
                value = raw,
                onValueChange = { newValue ->
                    values[spec.name] = newValue
                    errors.remove(spec.name)
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = spec.name + if (spec.required) "（必填）" else "") },
                isError = spec.name in errors,
                supportingText = { errors[spec.name]?.let { Text(text = it) } },
                singleLine = true
            )
        }
        Button(
            onClick = {
                var allValid = true
                for (spec in form.fields) {
                    val message = validate(spec, values[spec.name] ?: "")
                    if (message == null) {
                        errors.remove(spec.name)
                    } else {
                        errors[spec.name] = message
                        allValid = false
                    }
                }
                if (allValid) submitted = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "提交")
        }
        if (submitted) {
            Text(
                text = "提交成功：" +
                    form.fields.joinToString(separator = "，") { "${it.name}=${values[it.name] ?: ""}" }
            )
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val profileForm = FormSpec.build(id = "profile") {
            text("昵称") {
                required()
                minLength(2)
            }
            number("年龄") {
                required()
                range(min = 1, max = 120)
            }
        }
        setContent {
            DynamicFormScreen(form = profileForm)
        }
    }
}
// 运行：MainActivity 已内置 profile 表单。
// 预期效果: 页面出现「表单：profile」与两个必填输入框；空提交、非法值、合法值三档现象见正文①至④发。