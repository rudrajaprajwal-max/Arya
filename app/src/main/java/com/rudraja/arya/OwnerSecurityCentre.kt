package com.rudraja.arya

import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
internal fun OwnerSecurityCentre() {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val queue = remember { SecureApprovalQueue(context) }
    val scope = rememberCoroutineScope()
    var pending by remember { mutableStateOf<List<ApprovalRequest>>(emptyList()) }
    var history by remember { mutableStateOf<List<ApprovalRequest>>(emptyList()) }
    var audit by remember { mutableStateOf<List<ApprovalAuditEvent>>(emptyList()) }
    var availability by remember { mutableStateOf<OwnerBiometricAvailability?>(null) }
    var message by remember { mutableStateOf("Approval queue is local and encrypted with Android Keystore.") }
    var busy by remember { mutableStateOf(false) }

    fun refresh() {
        runCatching {
            pending = queue.pending()
            history = queue.history()
            audit = queue.auditTrail()
            availability = activity?.let { OwnerBiometricGate(it).availability() }
        }.onFailure { message = "Security store locked: ${it.message ?: "integrity verification failed"}" }
    }
    LaunchedEffect(Unit) { refresh() }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("OWNER SECURITY CENTRE", color = Color(0xFFE9C47A), style = MaterialTheme.typography.headlineSmall)
        Text("Strong biometric only · No App PIN fallback", color = Color(0xFF55D6D0))
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF14243A))) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Owner biometric", color = Color.White, style = MaterialTheme.typography.titleMedium)
                Text(
                    when (availability) {
                        OwnerBiometricAvailability.AVAILABLE -> "Strong biometric is available on this device."
                        OwnerBiometricAvailability.NOT_ENROLLED -> "No strong biometric enrolled. Enrol fingerprint/face in Android settings."
                        OwnerBiometricAvailability.NO_HARDWARE -> "This device has no biometric hardware."
                        OwnerBiometricAvailability.TEMPORARILY_UNAVAILABLE -> "Biometric hardware is temporarily unavailable."
                        OwnerBiometricAvailability.UNSUPPORTED -> "Strong biometric authentication is unsupported."
                        null -> "Checking device capability…"
                    },
                    color = Color(0xFFB9CBE0)
                )
                Text("Every approval requires a fresh Android BIOMETRIC_STRONG verification.", color = Color(0xFFB9CBE0))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { refresh() }) { Text("Refresh") }
            Text("Pending: ${pending.size}  ·  Total: ${history.size}", color = Color.White)
        }
        Text(message, color = Color(0xFFE9C47A))
        Text("PENDING APPROVALS", color = Color(0xFF55D6D0), style = MaterialTheme.typography.titleMedium)
        if (pending.isEmpty()) Text("No pending approvals. No sample requests are inserted.", color = Color(0xFFB9CBE0))
        LazyColumn(Modifier.weight(1f, fill = true), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(pending, key = { it.id }) { item ->
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF14243A))) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(item.ownerAction, color = Color(0xFFE9C47A), style = MaterialTheme.typography.titleMedium)
                        Text(item.summary, color = Color.White)
                        Text("Requested by: ${item.requestedBy}", color = Color(0xFFB9CBE0))
                        Text("Payload SHA-256: ${item.payloadSha256}", color = Color(0xFF8EA9C8), style = MaterialTheme.typography.labelSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(enabled = !busy && availability == OwnerBiometricAvailability.AVAILABLE,
                                onClick = {
                                    val host = activity ?: return@Button
                                    scope.launch {
                                        busy = true
                                        when (val result = OwnerBiometricGate(host).authenticate("Approve: ${item.ownerAction}")) {
                                            is OwnerBiometricResult.Verified -> runCatching {
                                                queue.decide(item.id, true, result.proof, "Owner approved after biometric verification")
                                            }.onFailure { message = it.message ?: "Approval failed" }
                                            is OwnerBiometricResult.Failed -> message = "Biometric verification failed: ${result.message}"
                                            is OwnerBiometricResult.Unavailable -> message = "Biometric unavailable: ${result.availability}"
                                        }
                                        busy = false
                                        refresh()
                                    }
                                }) { Text("Approve") }
                            OutlinedButton(enabled = !busy && availability == OwnerBiometricAvailability.AVAILABLE,
                                onClick = {
                                    val host = activity ?: return@OutlinedButton
                                    scope.launch {
                                        busy = true
                                        when (val result = OwnerBiometricGate(host).authenticate("Reject: ${item.ownerAction}")) {
                                            is OwnerBiometricResult.Verified -> runCatching {
                                                queue.decide(item.id, false, result.proof, "Owner rejected after biometric verification")
                                            }.onFailure { message = it.message ?: "Rejection failed" }
                                            is OwnerBiometricResult.Failed -> message = "Biometric verification failed: ${result.message}"
                                            is OwnerBiometricResult.Unavailable -> message = "Biometric unavailable: ${result.availability}"
                                        }
                                        busy = false
                                        refresh()
                                    }
                                }) { Text("Reject") }
                        }
                    }
                }
            }
        }
        Text("AUDIT TRAIL · ${audit.size} EVENTS", color = Color(0xFF55D6D0), style = MaterialTheme.typography.titleMedium)
        Text("Audit integrity is verified when the encrypted store is read. Latest: ${audit.lastOrNull()?.action ?: "No events"}",
            color = Color(0xFFB9CBE0))
        Text("Decision history: ${history.count { it.state != ApprovalState.PENDING }} completed · ${history.count { it.state == ApprovalState.EXPIRED }} expired",
            color = Color(0xFF8EA9C8))
    }
}
