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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ResellerQuote
import com.example.model.SabinaCatalog
import com.example.model.formatInr
import com.example.ui.components.SabinaMonogramLogo
import com.example.ui.components.shareText
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.Charcoal
import com.example.ui.theme.DustyPurple
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.OnGoldContainer
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SuccessGreen

@Composable
fun ResellerCalculatorScreen(
    savedQuotes: List<ResellerQuote>,
    onSaveQuote: (ResellerQuote) -> Unit,
    onDeleteQuote: (Long) -> Unit
) {
    val context = LocalContext.current
    var selectedProductTitle by remember { mutableStateOf("Custom Item") }
    var wholesaleText by remember { mutableStateOf("899") }
    var marginSlider by remember { mutableFloatStateOf(280f) }
    var quantity by remember { mutableIntStateOf(1) }
    var shippingText by remember { mutableStateOf("0") }
    var codText by remember { mutableStateOf("0") }
    var couponText by remember { mutableStateOf("0") }
    var gstPercent by remember { mutableIntStateOf(0) }

    val wholesale = wholesaleText.toIntOrNull() ?: 0
    val marginPerUnit = marginSlider.toInt().coerceAtLeast(0)
    val shippingFee = shippingText.toIntOrNull() ?: 0
    val codFee = codText.toIntOrNull() ?: 0
    val couponSaving = couponText.toIntOrNull() ?: 0

    val baseTotal = wholesale * quantity
    val totalMargin = marginPerUnit * quantity
    val preTaxCustomerPrice = (baseTotal + totalMargin + shippingFee + codFee - couponSaving).coerceAtLeast(0)
    val gstAmount = (preTaxCustomerPrice * gstPercent) / 100
    val finalCustomerQuote = preTaxCustomerPrice + gstAmount
    val customerUnitQuote = if (quantity > 0) finalCustomerQuote / quantity else finalCustomerQuote
    val netProfit = (totalMargin + couponSaving).coerceAtLeast(0)
    val profitPercent = if (baseTotal > 0) ((netProfit * 100f) / baseTotal).toInt() else 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SabinaMonogramLogo(size = 38.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Reseller Margin Studio",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Price items accurately & earn 0% commission profit",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Quick-pick a product from Sabina Catalog
        item {
            Column(modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    text = "Quick Fill From Catalog",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(SabinaCatalog.products.take(6)) { product ->
                        Surface(
                            onClick = {
                                selectedProductTitle = product.title
                                wholesaleText = product.price.toString()
                                marginSlider = product.suggestedMargin.toFloat()
                            },
                            color = if (selectedProductTitle == product.title) DustyPurple
                            else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (selectedProductTitle == product.title) AntiqueGold
                                else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = product.categoryName,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selectedProductTitle == product.title) ChampagneGold
                                    else DustyPurple
                                )
                                Text(
                                    text = formatInr(product.price),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedProductTitle == product.title) Color.White
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Gold & Charcoal Live Profit Summary Hero Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("reseller_profit_summary_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Charcoal, Color(0xFF3E2D44))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "YOUR NET PROFIT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp,
                                color = ChampagneGold
                            )
                            Surface(
                                color = AntiqueGold.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(99.dp),
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "$profitPercent% MARGIN",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = formatInr(netProfit),
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 38.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = ChampagneGold.copy(alpha = 0.25f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            SummaryMetric("Customer Pays", formatInr(finalCustomerQuote), ChampagneGold)
                            SummaryMetric("Unit Quote", formatInr(customerUnitQuote), Color.White)
                            SummaryMetric("Wholesale Cost", formatInr(baseTotal), Color(0xFFD2C7D6))
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            color = Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                ProjectionItem("10 orders/mo", formatInr(netProfit * 10))
                                ProjectionItem("25 orders/mo", formatInr(netProfit * 25))
                                ProjectionItem("50 orders/mo", formatInr(netProfit * 50))
                            }
                        }
                    }
                }
            }
        }

        // Inputs Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Calculate,
                            contentDescription = null,
                            tint = DustyPurple,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Configure Pricing", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = selectedProductTitle,
                        onValueChange = { selectedProductTitle = it },
                        label = { Text("Item Label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = wholesaleText,
                            onValueChange = {
                                if (it.length <= 6 && it.all(Char::isDigit)) wholesaleText = it
                            },
                            label = { Text("Wholesale (₹)") },
                            prefix = { Text("₹") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("calc_wholesale_input")
                        )
                        OutlinedTextField(
                            value = couponText,
                            onValueChange = {
                                if (it.length <= 5 && it.all(Char::isDigit)) couponText = it
                            },
                            label = { Text("Coupon Saved") },
                            prefix = { Text("₹") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Profit Margin / Unit", style = MaterialTheme.typography.titleSmall)
                        Text(
                            formatInr(marginPerUnit),
                            style = MaterialTheme.typography.titleMedium,
                            color = SuccessGreen
                        )
                    }
                    Slider(
                        value = marginSlider,
                        onValueChange = { marginSlider = it },
                        valueRange = 0f..1500f,
                        colors = SliderDefaults.colors(
                            thumbColor = AntiqueGold,
                            activeTrackColor = DustyPurple
                        ),
                        modifier = Modifier.testTag("calc_margin_slider")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 25, 35, 50).forEach { pct ->
                            Surface(
                                onClick = {
                                    marginSlider = ((wholesale * pct) / 100f).coerceIn(0f, 1500f)
                                },
                                color = GoldContainer,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "+$pct%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnGoldContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Quantity selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Order Quantity", style = MaterialTheme.typography.titleSmall)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { if (quantity > 1) quantity-- },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("calc_qty_minus")
                            ) {
                                Text("−", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "$quantity",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            OutlinedButton(
                                onClick = { if (quantity < 50) quantity++ },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("calc_qty_plus")
                            ) {
                                Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = shippingText,
                            onValueChange = {
                                if (it.length <= 4 && it.all(Char::isDigit)) shippingText = it
                            },
                            label = { Text("Shipping Fee") },
                            prefix = { Text("₹") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = codText,
                            onValueChange = {
                                if (it.length <= 4 && it.all(Char::isDigit)) codText = it
                            },
                            label = { Text("COD Fee") },
                            prefix = { Text("₹") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("GST Pass-Through", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0, 5, 12, 18).forEach { rate ->
                            FilterChip(
                                selected = gstPercent == rate,
                                onClick = { gstPercent = rate },
                                label = { Text("$rate%") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DustyPurple,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                onSaveQuote(
                                    ResellerQuote(
                                        title = selectedProductTitle.ifBlank { "Custom Quote" },
                                        wholesalePrice = wholesale,
                                        marginAmount = marginPerUnit,
                                        quantity = quantity,
                                        shippingFee = shippingFee,
                                        codFee = codFee,
                                        gstPercent = gstPercent,
                                        couponDiscount = couponSaving,
                                        customerUnitTotal = customerUnitQuote,
                                        netProfitTotal = netProfit
                                    )
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("calc_save_quote_button")
                        ) {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save")
                        }

                        Button(
                            onClick = {
                                shareText(
                                    context = context,
                                    subject = "Price Quote — $selectedProductTitle",
                                    body = "$selectedProductTitle\n" +
                                        "Qty: $quantity\n" +
                                        "Offer Price: ${formatInr(finalCustomerQuote)} " +
                                        (if (quantity > 1) "(${formatInr(customerUnitQuote)} each)\n" else "\n") +
                                        "Includes Free Quality Check & 7-Day Easy Returns.\n" +
                                        "COD & UPI Accepted. Reply to confirm your order!"
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Charcoal,
                                contentColor = ChampagneGold
                            ),
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("calc_share_quote_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share Quote")
                        }
                    }
                }
            }
        }

        // Saved quotes history
        if (savedQuotes.isNotEmpty()) {
            item {
                Text(
                    text = "Saved Margin Quotes",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
            items(savedQuotes, key = { it.id }) { quote ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.TrendingUp,
                            contentDescription = null,
                            tint = AntiqueGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = quote.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Quote ${formatInr(quote.customerUnitTotal)} × ${quote.quantity} · Profit ${formatInr(quote.netProfitTotal)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SuccessGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        IconButton(onClick = { onDeleteQuote(quote.id) }) {
                            Icon(
                                Icons.Filled.DeleteOutline,
                                contentDescription = "Delete quote",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetric(label: String, value: String, valueColor: Color) {
    Column {
        Text(label, fontSize = 10.sp, color = Color(0xFFB9AEBE))
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@Composable
private fun ProjectionItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 10.sp, color = Color(0xFFCBBFD0))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ChampagneGold)
    }
}
