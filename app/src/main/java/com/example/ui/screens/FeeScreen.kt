package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.Payment
import com.example.ui.viewmodel.CollegeViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun FeeScreen(
    viewModel: CollegeViewModel,
    modifier: Modifier = Modifier
) {
    val activeStudent by viewModel.selectedStudent.collectAsStateWithLifecycle()
    val studentPayments by viewModel.selectedStudentPayments.collectAsStateWithLifecycle()

    val pendingDues = studentPayments.filter { it.status == "Pending" }
    val paidDues = studentPayments.filter { it.status == "Paid" }

    var paymentToProcess by remember { mutableStateOf<Payment?>(null) }
    var isProcessingPayment by remember { mutableStateOf(false) }
    var paymentStep by remember { mutableStateOf(0) } // 0: Form, 1: Loading Tunnel, 2: Loading Bank, 3: Success Receipt
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Screen Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Payment,
                        contentDescription = "Fees",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Academy Fee Portal",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Track invoice dues and process digital payments securely",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Outstanding Invoices Header
            Text(
                text = "Outstanding Invoices & Dues",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp)
            )

            if (pendingDues.isEmpty()) {
                // All Dues Paid
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Clear", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "Zero Pending Dues!",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "All invoices are cleared. Academic standing is in perfect order.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(pendingDues) { payment ->
                        PendingFeeCard(
                            payment = payment,
                            onPayNow = {
                                paymentToProcess = payment
                                paymentStep = 0
                                isProcessingPayment = true
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Payment Logs/History Header
            Text(
                text = "Secure Payment History & Receipts",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            if (paidDues.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No prior payments registered.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("payments_history_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(paidDues) { payment ->
                        PaidFeeCard(payment = payment)
                    }
                }
            }
        }

        // Secure checkout transaction flow overlay dialog
        if (isProcessingPayment && paymentToProcess != null) {
            val invoice = paymentToProcess!!

            var selectedMethod by remember { mutableStateOf("Credit/Debit Card") }
            var accountNumber by remember { mutableStateOf("") }
            var cvvNumber by remember { mutableStateOf("") }
            var cardholderName by remember { mutableStateOf("") }
            var validationError by remember { mutableStateOf(false) }

            val generatedTxId = remember { "TXN-" + System.currentTimeMillis().toString().takeLast(10) }

            AlertDialog(
                onDismissRequest = {
                    if (paymentStep == 0 || paymentStep == 3) {
                        isProcessingPayment = false
                        paymentToProcess = null
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = "Secure Payment Gate",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (paymentStep == 3) "Transaction Receipt" else "Secure Gateway Portal",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                text = {
                    when (paymentStep) {
                        0 -> {
                            // Payment method entry form
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Payable: Rs ${invoice.amount.toInt()} for ${invoice.purpose}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Text(
                                    text = "Choose Payment Channel:",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val channels = listOf("Credit/Debit Card", "EasyPaisa / JazzCash")
                                    channels.forEach { channel ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (selectedMethod == channel) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.surfaceVariant
                                                )
                                                .clickable { selectedMethod = channel }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = channel,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (selectedMethod == channel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                if (selectedMethod == "Credit/Debit Card") {
                                    OutlinedTextField(
                                        value = accountNumber,
                                        onValueChange = { accountNumber = it },
                                        label = { Text("16-Digit Card Number") },
                                        placeholder = { Text("4000 1234 5678 9010") },
                                        modifier = Modifier.fillMaxWidth().testTag("payment_card_input"),
                                        singleLine = true
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = cvvNumber,
                                            onValueChange = { cvvNumber = it },
                                            label = { Text("CVV/Pin") },
                                            placeholder = { Text("123") },
                                            modifier = Modifier.weight(1f).testTag("payment_cvv_input"),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = cardholderName,
                                            onValueChange = { cardholderName = it },
                                            label = { Text("Cardholder Name") },
                                            modifier = Modifier.weight(2f).testTag("payment_name_input"),
                                            singleLine = true
                                        )
                                    }
                                } else {
                                    OutlinedTextField(
                                        value = accountNumber,
                                        onValueChange = { accountNumber = it },
                                        label = { Text("Mobile Account Number") },
                                        placeholder = { Text("0300 1234567") },
                                        modifier = Modifier.fillMaxWidth().testTag("payment_phone_input"),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = cardholderName,
                                        onValueChange = { cardholderName = it },
                                        label = { Text("Account Holder Name") },
                                        modifier = Modifier.fillMaxWidth().testTag("payment_holder_input"),
                                        singleLine = true
                                    )
                                }

                                if (validationError) {
                                    Text(
                                        "Please complete the billing details correctly.",
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                        1 -> {
                            // Loading Step 1: Secure Tunnel
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    "Securing transaction tunnel...",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    "Establishing AES-256 encrypted pathway",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                        2 -> {
                            // Loading Step 2: Gateway validation
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    "Validating with institutional partner bank...",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    "Authenticating billing verification registers",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                        3 -> {
                            // Success Receipt
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("payment_success_receipt")
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = "Success", tint = Color.White, modifier = Modifier.size(32.dp))
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Payment Complete!",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Receipt generated successfully",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Gray
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // Digital Receipt card representation
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        ReceiptRow("Institute", "Star College & Academy")
                                        ReceiptRow("Transaction ID", generatedTxId)
                                        ReceiptRow("Amount Paid", "Rs ${invoice.amount.toInt()}.00")
                                        ReceiptRow("Purpose", invoice.purpose)
                                        ReceiptRow("Method", selectedMethod)
                                        ReceiptRow("Payer", activeStudent?.name ?: "Student")
                                        ReceiptRow("Roll Number", invoice.studentRollNo)
                                        ReceiptRow("Date", SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date()))
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    if (paymentStep == 0) {
                        Button(
                            onClick = {
                                if (accountNumber.isBlank() || cardholderName.isBlank()) {
                                    validationError = true
                                } else {
                                    validationError = false
                                    coroutineScope.launch {
                                        paymentStep = 1
                                        delay(1200)
                                        paymentStep = 2
                                        delay(1200)
                                        // Save payment status change in database
                                        viewModel.payPendingFee(invoice)
                                        paymentStep = 3
                                    }
                                }
                            },
                            modifier = Modifier.testTag("payment_gateway_pay_button")
                        ) {
                            Text("Process Secure Payment")
                        }
                    } else if (paymentStep == 3) {
                        Button(
                            onClick = {
                                isProcessingPayment = false
                                paymentToProcess = null
                            },
                            modifier = Modifier.testTag("payment_gateway_done_button")
                        ) {
                            Text("Done & Close")
                        }
                    }
                },
                dismissButton = {
                    if (paymentStep == 0) {
                        TextButton(onClick = {
                            isProcessingPayment = false
                            paymentToProcess = null
                        }) {
                            Text("Cancel")
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
    }
}

@Composable
fun PendingFeeCard(
    payment: Payment,
    onPayNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pending_fee_card_${payment.id}")
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = "Pending Due",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = payment.purpose,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    text = "Rs ${payment.amount.toInt()}.00",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.error
                )
            }
            Button(
                onClick = onPayNow,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("pay_button_${payment.id}")
            ) {
                Text("Pay Now", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun PaidFeeCard(
    payment: Payment,
    modifier: Modifier = Modifier
) {
    val dateString = remember(payment.timestamp) {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        sdf.format(Date(payment.timestamp))
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("paid_fee_card_${payment.transactionId}")
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Cleared",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = payment.purpose,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Transaction: ${payment.transactionId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Paid on $dateString via ${payment.paymentMethod}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
            Text(
                text = "Rs ${payment.amount.toInt()}",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
