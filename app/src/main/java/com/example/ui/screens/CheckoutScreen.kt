package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderEntity
import com.example.model.CheckoutFormState
import com.example.model.IndianStates
import com.example.model.PaymentMethods
import com.example.model.formatInr
import com.example.ui.CartPricingSummary
import com.example.ui.components.SabinaBackTopBar
import com.example.ui.components.SabinaMonogramLogo
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.Charcoal
import com.example.ui.theme.DustyPurple
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.OnGoldContainer
import com.example.ui.theme.SuccessGreen

@Composable
fun CheckoutScreen(
    form: CheckoutFormState,
    summary: CartPricingSummary,
    placedOrder: OrderEntity?,
    onUpdateForm: ((CheckoutFormState) -> CheckoutFormState) -> Unit,
    onPlaceOrder: () -> Unit,
    onTrackOrder: (String) -> Unit,
    onDismissConfirmation: () -> Unit,
    onBack: () -> Unit
) {
    var showErrors by remember { mutableStateOf(false) }

    val nameValid = form.fullName.trim().length >= 2
    val phoneValid = form.phone.length == 10 && form.phone.all { it.isDigit() }
    val addressValid = form.addressLine.trim().length >= 5
    val cityValid = form.city.trim().length >= 2
    val pinValid = form.pincode.length == 6 && form.pincode.all { it.isDigit() }
    val isFormValid = nameValid && phoneValid && addressValid && cityValid && pinValid

    if (placedOrder != null) {
        AlertDialog(
            onDismissRequest = onDismissConfirmation,
            icon = { SabinaMonogramLogo(size = 54.dp) },
            title = {
                Text(
                    "Order Confirmed!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Order #${placedOrder.orderId}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SuccessGreen
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = placedOrder.itemsSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Total: ${formatInr(placedOrder.grandTotal)} · ${placedOrder.paymentMethod}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (placedOrder.resellerMarginTotal > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = GoldContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Reseller Profit Earned: ${formatInr(placedOrder.resellerMarginTotal)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnGoldContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { onTrackOrder(placedOrder.orderId) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Charcoal,
                        contentColor = ChampagneGold
                    ),
                    modifier = Modifier.testTag("confirm_track_order_button")
                ) {
                    Text("Track Order")
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SabinaBackTopBar(title = "Checkout", onBack = onBack)
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            formatInr(summary.finalPayable),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${summary.totalItemCount} item${if (summary.totalItemCount > 1) "s" else ""} · ${form.paymentMethod}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            if (isFormValid) {
                                onPlaceOrder()
                            } else {
                                showErrors = true
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DustyPurple,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                        modifier = Modifier.testTag("place_order_button")
                    ) {
                        Text("Place Order", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Delivery Address Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.LocalShipping,
                                contentDescription = null,
                                tint = DustyPurple,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Delivery Address (India)", style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = form.fullName,
                            onValueChange = { v -> onUpdateForm { it.copy(fullName = v) } },
                            label = { Text("Full Name") },
                            singleLine = true,
                            isError = showErrors && !nameValid,
                            supportingText = { if (showErrors && !nameValid) Text("Enter recipient name") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_name_input")
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = form.phone,
                            onValueChange = { v ->
                                if (v.length <= 10 && v.all(Char::isDigit)) {
                                    onUpdateForm { it.copy(phone = v) }
                                }
                            },
                            label = { Text("10-Digit Mobile Number") },
                            prefix = { Text("+91 ") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            isError = showErrors && !phoneValid,
                            supportingText = { if (showErrors && !phoneValid) Text("Enter 10-digit mobile number") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_phone_input")
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = form.addressLine,
                            onValueChange = { v -> onUpdateForm { it.copy(addressLine = v) } },
                            label = { Text("House / Flat, Building, Street & Area") },
                            isError = showErrors && !addressValid,
                            supportingText = { if (showErrors && !addressValid) Text("Enter street address") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_address_input")
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = form.city,
                                onValueChange = { v -> onUpdateForm { it.copy(city = v) } },
                                label = { Text("City / Town") },
                                singleLine = true,
                                isError = showErrors && !cityValid,
                                supportingText = { if (showErrors && !cityValid) Text("Required") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("checkout_city_input")
                            )
                            OutlinedTextField(
                                value = form.pincode,
                                onValueChange = { v ->
                                    if (v.length <= 6 && v.all(Char::isDigit)) {
                                        onUpdateForm { it.copy(pincode = v) }
                                    }
                                },
                                label = { Text("Pincode") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = showErrors && !pinValid,
                                supportingText = { if (showErrors && !pinValid) Text("6 digits") },
                                modifier = Modifier
                                    .weight(0.9f)
                                    .testTag("checkout_pincode_input")
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text("State", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(vertical = 6.dp)
                        ) {
                            items(IndianStates) { state ->
                                FilterChip(
                                    selected = form.state == state,
                                    onClick = { onUpdateForm { it.copy(state = state) } },
                                    label = { Text(state, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DustyPurple,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Reseller White-Label Switch
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = GoldContainer,
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Reseller Order (Discreet Invoice)",
                                style = MaterialTheme.typography.titleSmall,
                                color = OnGoldContainer
                            )
                            Text(
                                "Hides Sabina pricing & displays your final customer price.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnGoldContainer.copy(alpha = 0.8f)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = form.isResellerOrder || summary.resellerMarginTotal > 0,
                            onCheckedChange = { checked -> onUpdateForm { it.copy(isResellerOrder = checked) } },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ChampagneGold,
                                checkedTrackColor = Charcoal
                            )
                        )
                    }
                }
            }

            // Payment Method Selector
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Payment Method", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))

                        PaymentMethods.forEachIndexed { idx, (method, subtitle) ->
                            val icon = when (method) {
                                "UPI" -> Icons.Filled.QrCode2
                                "Cash on Delivery" -> Icons.Filled.Payments
                                "Card" -> Icons.Filled.CreditCard
                                else -> Icons.Filled.AccountBalance
                            }
                            Surface(
                                onClick = { onUpdateForm { it.copy(paymentMethod = method) } },
                                color = if (form.paymentMethod == method) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else Color.Transparent,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("payment_option_$method")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = form.paymentMethod == method,
                                        onClick = { onUpdateForm { it.copy(paymentMethod = method) } },
                                        colors = RadioButtonDefaults.colors(selectedColor = DustyPurple)
                                    )
                                    Icon(
                                        icon,
                                        contentDescription = null,
                                        tint = Charcoal,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(method, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            if (idx < PaymentMethods.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }

            // Order summary footer inside list
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Payment Summary", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Items Subtotal", style = MaterialTheme.typography.bodyMedium)
                            Text(formatInr(summary.subtotal), style = MaterialTheme.typography.bodyMedium)
                        }
                        if (summary.couponDiscount > 0) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Coupon (${summary.coupon?.code})", style = MaterialTheme.typography.bodyMedium, color = SuccessGreen)
                                Text("-${formatInr(summary.couponDiscount)}", style = MaterialTheme.typography.bodyMedium, color = SuccessGreen)
                            }
                        }
                        if (summary.resellerMarginTotal > 0) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Reseller Margin", style = MaterialTheme.typography.bodyMedium, color = AntiqueGold)
                                Text("+${formatInr(summary.resellerMarginTotal)}", style = MaterialTheme.typography.bodyMedium, color = AntiqueGold)
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Delivery", style = MaterialTheme.typography.bodyMedium)
                            Text("FREE", style = MaterialTheme.typography.bodyMedium, color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Payable", style = MaterialTheme.typography.titleMedium)
                            Text(formatInr(summary.finalPayable), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
