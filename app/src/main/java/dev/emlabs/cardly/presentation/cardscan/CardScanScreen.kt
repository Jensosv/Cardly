package dev.emlabs.cardly.presentation.cardscan

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.emlabs.cardly.R
import dev.emlabs.cardly.domain.model.GreetingPeriod
import dev.emlabs.cardly.presentation.components.AlertDialogState
import dev.emlabs.cardly.presentation.components.AlertType
import dev.emlabs.cardly.presentation.components.CardlyAlertDialog
import dev.emlabs.cardly.presentation.components.PhysicalCardView
import dev.emlabs.cardly.presentation.theme.CardlyTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun CardScanScreen(
    scannerController: CardScannerController,
    onLoggedOut: () -> Unit,
    viewModel: CardScanViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(scannerController) {
        scannerController.outcomes.collect { outcome ->
            viewModel.onScannerOutcome(outcome)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                CardScanEvent.LaunchCardScanner -> scannerController.launch()
                is CardScanEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                CardScanEvent.NavigateToLogin -> onLoggedOut()
            }
        }
    }

    CardScanContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onCardDigitsChange = viewModel::onCardDigitsChange,
        onScanClick = viewModel::onScanClick,
        onSaveClick = viewModel::onSaveClick,
        onLogoutClick = viewModel::onLogoutClick,
        onConfirmLogout = viewModel::onConfirmLogout,
        onDismissLogoutConfirmation = viewModel::onDismissLogoutConfirmation,
        onDismissDialog = viewModel::onDismissDialog
    )
}

@Composable
private fun CardScanContent(
    uiState: CardScanUiState,
    snackbarHostState: SnackbarHostState,
    onCardDigitsChange: (String) -> Unit,
    onScanClick: () -> Unit,
    onSaveClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onConfirmLogout: () -> Unit,
    onDismissLogoutConfirmation: () -> Unit,
    onDismissDialog: () -> Unit
) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (uiState.showLogoutConfirmation) {
        CardlyAlertDialog(
            state = AlertDialogState(
                title = stringResource(R.string.logout_title),
                message = stringResource(R.string.logout_message),
                type = AlertType.WARNING,
                confirmText = stringResource(R.string.action_accept),
                dismissText = stringResource(R.string.action_cancel)
            ),
            onConfirm = onConfirmLogout,
            onDismiss = onDismissLogoutConfirmation
        )
    }

    uiState.alertDialog?.let { dialogState ->
        CardlyAlertDialog(
            state = dialogState,
            onConfirm = onDismissDialog,
            onDismiss = onDismissDialog
        )
    }

    val (greetingTextRes, greetingIconRes) = when (uiState.greetingPeriod) {
        GreetingPeriod.MORNING -> R.string.greeting_morning to R.drawable.sun_icon
        GreetingPeriod.AFTERNOON -> R.string.greeting_afternoon to R.drawable.noon_sun_icon
        GreetingPeriod.NIGHT -> R.string.greeting_night to R.drawable.moon_stars_fill_icon
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center
                ) {
                    GreetingHeaderRow(
                        greetingIconRes = greetingIconRes,
                        greetingTextRes = greetingTextRes,
                        onLogoutClick = onLogoutClick
                    )

                    if (uiState.userEmail.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.welcome_user, uiState.userEmail),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    CardActionButtons(
                        uiState = uiState,
                        onScanClick = onScanClick,
                        onSaveClick = onSaveClick
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    PhysicalCardView(
                        cardDigits = uiState.cardDigits,
                        onCardDigitsChange = onCardDigitsChange,
                        enabled = !uiState.isSaving,
                        modifier = Modifier.widthIn(max = 420.dp)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                GreetingHeaderRow(
                    greetingIconRes = greetingIconRes,
                    greetingTextRes = greetingTextRes,
                    onLogoutClick = onLogoutClick
                )

                if (uiState.userEmail.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.welcome_user, uiState.userEmail),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                PhysicalCardView(
                    cardDigits = uiState.cardDigits,
                    onCardDigitsChange = onCardDigitsChange,
                    enabled = !uiState.isSaving
                )

                Spacer(modifier = Modifier.height(4.dp))

                CardActionButtons(
                    uiState = uiState,
                    onScanClick = onScanClick,
                    onSaveClick = onSaveClick
                )
            }
        }
    }
}

@Composable
private fun GreetingHeaderRow(
    greetingIconRes: Int,
    greetingTextRes: Int,
    onLogoutClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(id = greetingIconRes),
                contentDescription = null,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(id = greetingTextRes),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(onClick = onLogoutClick) {
            Icon(
                painter = painterResource(id = R.drawable.logout_icon),
                contentDescription = stringResource(R.string.logout_title),
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun CardActionButtons(
    uiState: CardScanUiState,
    onScanClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onScanClick,
            enabled = !uiState.isSaving,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.credit_card_scan_outline_icon),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.scan_card_button),
                style = MaterialTheme.typography.titleMedium
            )
        }

        AnimatedVisibility(visible = uiState.cardDigits.isNotEmpty()) {
            Button(
                onClick = onSaveClick,
                enabled = uiState.canSave,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = stringResource(R.string.save_card_button),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Preview(name = "Portrait - Light", showBackground = true, showSystemUi = true)
@Composable
private fun CardScanPortraitLightPreview() {
    CardlyTheme(darkTheme = false) {
        CardScanContent(
            uiState = CardScanUiState(
                userEmail = "demo@emlabs.dev",
                greetingPeriod = GreetingPeriod.MORNING,
                cardDigits = "5241890012345678"
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onCardDigitsChange = {},
            onScanClick = {},
            onSaveClick = {},
            onLogoutClick = {},
            onConfirmLogout = {},
            onDismissLogoutConfirmation = {},
            onDismissDialog = {}
        )
    }
}

@Preview(
    name = "Portrait - Dark",
    showBackground = true,
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun CardScanPortraitDarkPreview() {
    CardlyTheme(darkTheme = true) {
        CardScanContent(
            uiState = CardScanUiState(
                userEmail = "demo@emlabs.dev",
                greetingPeriod = GreetingPeriod.NIGHT,
                cardDigits = ""
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onCardDigitsChange = {},
            onScanClick = {},
            onSaveClick = {},
            onLogoutClick = {},
            onConfirmLogout = {},
            onDismissLogoutConfirmation = {},
            onDismissDialog = {}
        )
    }
}

@Preview(
    name = "Landscape - Light",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape"
)
@Composable
private fun CardScanLandscapePreview() {
    CardlyTheme(darkTheme = false) {
        CardScanContent(
            uiState = CardScanUiState(
                userEmail = "demo@emlabs.dev",
                greetingPeriod = GreetingPeriod.AFTERNOON,
                cardDigits = "5241890012345678"
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onCardDigitsChange = {},
            onScanClick = {},
            onSaveClick = {},
            onLogoutClick = {},
            onConfirmLogout = {},
            onDismissLogoutConfirmation = {},
            onDismissDialog = {}
        )
    }
}
