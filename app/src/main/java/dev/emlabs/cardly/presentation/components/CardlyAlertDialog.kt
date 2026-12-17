package dev.emlabs.cardly.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.emlabs.cardly.presentation.theme.CardlyOrange
import dev.emlabs.cardly.presentation.theme.CardlyTheme
import dev.emlabs.cardly.presentation.theme.SuccessGreen

enum class AlertType {
    INFO,
    SUCCESS,
    WARNING,
    ERROR
}

data class AlertDialogState(
    val title: String,
    val message: String,
    val type: AlertType = AlertType.INFO,
    val confirmText: String = "Aceptar",
    val dismissText: String? = null
)

@Composable
fun CardlyAlertDialog(
    state: AlertDialogState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    cancelable: Boolean = true
) {
    val (iconVector, accentColor) = when (state.type) {
        AlertType.INFO -> Icons.Rounded.Info to Color(0xFF0288D1)
        AlertType.SUCCESS -> Icons.Rounded.CheckCircle to SuccessGreen
        AlertType.WARNING -> Icons.Rounded.Warning to CardlyOrange
        AlertType.ERROR -> Icons.Rounded.Error to MaterialTheme.colorScheme.error
    }

    Dialog(
        onDismissRequest = { if (cancelable) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = cancelable,
            dismissOnClickOutside = cancelable
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = state.title.uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                if (state.dismissText != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(text = state.dismissText)
                        }
                        Button(
                            onClick = onConfirm,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(text = state.confirmText)
                        }
                    }
                } else {
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(text = state.confirmText)
                    }
                }
            }
        }
    }
}

@Preview(name = "Dialog - Info", showBackground = true)
@Composable
private fun DialogInfoPreview() {
    CardlyTheme {
        CardlyAlertDialog(
            state = AlertDialogState("Información", "Mensaje informativo de ejemplo.", AlertType.INFO),
            onConfirm = {},
            onDismiss = {}
        )
    }
}

@Preview(name = "Dialog - Success", showBackground = true)
@Composable
private fun DialogSuccessPreview() {
    CardlyTheme {
        CardlyAlertDialog(
            state = AlertDialogState("Éxito", "Tarjeta registrada correctamente.", AlertType.SUCCESS),
            onConfirm = {},
            onDismiss = {}
        )
    }
}

@Preview(name = "Dialog - Warning", showBackground = true)
@Composable
private fun DialogWarningPreview() {
    CardlyTheme {
        CardlyAlertDialog(
            state = AlertDialogState(
                title = "Cerrar sesión",
                message = "¿Estás seguro de que deseas cerrar sesión?",
                type = AlertType.WARNING,
                confirmText = "Aceptar",
                dismissText = "Cancelar"
            ),
            onConfirm = {},
            onDismiss = {}
        )
    }
}

@Preview(name = "Dialog - Error", showBackground = true)
@Composable
private fun DialogErrorPreview() {
    CardlyTheme {
        CardlyAlertDialog(
            state = AlertDialogState("Error", "No se pudo completar la operación.", AlertType.ERROR),
            onConfirm = {},
            onDismiss = {}
        )
    }
}
