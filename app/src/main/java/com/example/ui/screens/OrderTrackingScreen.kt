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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderEntity
import com.example.model.OrderMilestone
import com.example.model.formatInr
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.SabinaAsyncImage
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.Charcoal
import com.example.ui.theme.DustyPurple
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.OnGoldContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrderTrackingScreen(
    orders: List<OrderEntity>,
    initialOrderId: String? = null,
    onAdvanceStatus: (OrderEntity) -> Unit,
    onBrowseHome: () -> Unit
) {
    var trackSearch by remember { mutableStateOf(initialOrderId ?: "") }
    var expandedOrderId by remember(initialOrderId, orders) {
        mutableStateOf(initialOrderId ?: orders.firstOrNull()?.orderId)
    }

    val displayedOrders = remember(orders, trackSearch) {
        val q = trackSearch.trim()
        if (q.isEmpty()) orders
        else orders.filter {
            it.orderId.contains(q, ignoreCase = true) ||
                it.itemsSummary.contains(q, ignoreCase = true) ||
                it.city.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Track Orders",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Live dispatch milestones & reseller profit ledger",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (orders.isNotEmpty()) {
                    OutlinedTextField(
                        value = trackSearch,
                        onValueChange = { trackSearch = it },
                        placeholder = { Text("Search by Order ID (e.g. SAB-4821)") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = DustyPurple) },
                        singleLine = true,
                        shape = RoundedCornerShape(99.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("order_search_input")
                    )
                }
            }
        }

        if (orders.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Filled.LocalShipping,
                    title = "No orders placed yet",
                    subtitle = "Complete checkout from your bag to unlock real-time step-by-step tracking from hub to doorstep.",
                    ctaLabel = "Browse Collection",
                    onCtaClick = onBrowseHome
                )
            }
        } else if (displayedOrders.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Filled.Search,
                    title = "Order not found",
                    subtitle = "No matching order ID found for \"$trackSearch\"."
                )
            }
        } else {
            items(displayedOrders, key = { it.orderId }) { order ->
                OrderTrackingCard(
                    order = order,
                    expanded = expandedOrderId == order.orderId,
                    onToggleExpand = {
                        expandedOrderId = if (expandedOrderId == order.orderId) null else order.orderId
                    },
                    onAdvanceStatus = { onAdvanceStatus(order) }
                )
            }
        }
    }
}

@Composable
private fun OrderTrackingCard(
    order: OrderEntity,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onAdvanceStatus: () -> Unit
) {
    val dateStr = remember(order.placedAtMillis) {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(order.placedAtMillis))
    }
    val currentMilestone = OrderMilestone.entries.getOrElse(order.statusStep) { OrderMilestone.PLACED }

    Surface(
        onClick = onToggleExpand,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (expanded) 1.5.dp else 1.dp,
            color = if (expanded) DustyPurple else MaterialTheme.colorScheme.outlineVariant
        ),
        shadowElevation = if (expanded) 2.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_card_${order.orderId}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    SabinaAsyncImage(
                        resId = order.heroImageRes,
                        contentDescription = order.itemsSummary,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#${order.orderId}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            color = if (order.statusStep == 4) SuccessGreenContainer
                            else MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(99.dp)
                        ) {
                            Text(
                                text = currentMilestone.label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (order.statusStep == 4) SuccessGreen else DustyPurple,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = order.itemsSummary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${formatInr(order.grandTotal)} · ${order.paymentMethod}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (order.resellerMarginTotal > 0) {
                            Surface(color = GoldContainer, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = "Profit ${formatInr(order.resellerMarginTotal)}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnGoldContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Placed on $dateStr · Delivering to ${order.city}, ${order.pincode}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))

                // 5-Step Vertical Tracking Timeline
                OrderMilestone.entries.forEachIndexed { idx, milestone ->
                    val completed = order.statusStep >= milestone.stepIndex
                    val isCurrent = order.statusStep == milestone.stepIndex
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            completed -> if (isCurrent && order.statusStep < 4) AntiqueGold else SuccessGreen
                                            else -> MaterialTheme.colorScheme.outlineVariant
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (completed) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = if (isCurrent && order.statusStep < 4) Charcoal else Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            if (idx < OrderMilestone.entries.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(30.dp)
                                        .background(
                                            if (order.statusStep > milestone.stepIndex) SuccessGreen
                                            else MaterialTheme.colorScheme.outlineVariant
                                        )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.padding(bottom = 12.dp)) {
                            Text(
                                text = milestone.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (completed) FontWeight.Bold else FontWeight.Medium,
                                color = if (completed) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = milestone.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Shipping details
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "${order.customerName} · +91 ${order.customerPhone}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "${order.addressLine}, ${order.city}, ${order.state} - ${order.pincode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (order.couponCode != null) {
                            Text(
                                text = "Coupon ${order.couponCode} saved ${formatInr(order.discountAmount)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SuccessGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                if (order.statusStep < 4) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onAdvanceStatus,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Charcoal,
                            contentColor = ChampagneGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("advance_status_${order.orderId}")
                    ) {
                        Text("Advance Tracking Status")
                    }
                }
            }
        }
    }
}
