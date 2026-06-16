package id.komarasa.pos.features.pos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.komarasa.pos.data.model.CartItem
import id.komarasa.pos.data.model.Product
import id.komarasa.pos.util.CurrencyFormatter

@Composable
fun CartItemRow(
    cartItem: CartItem,
    onAddToCart: (Product) -> Unit,
    onReduceQuantity: (Product) -> Unit,
    primaryColor: Color,
    testTagSuffix: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .background(Color(0xFFFCFCFC), RoundedCornerShape(8.dp))
            .border(1.dp, Color(0xFFF3F4F6), RoundedCornerShape(8.dp))
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = cartItem.product.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = Color.Black
            )
            Text(
                text = "${CurrencyFormatter.formatRupiah(cartItem.product.price)} x ${cartItem.quantity}",
                fontSize = 12.sp,
                color = Color(0xFF5D4037)
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
                    .clickable { onReduceQuantity(cartItem.product) }
                    .testTag("reduce_qty_${cartItem.product.id}$testTagSuffix"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Reduce",
                    modifier = Modifier.size(12.dp),
                    tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "${cartItem.quantity}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 2.dp),
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(primaryColor, RoundedCornerShape(6.dp))
                    .clickable { onAddToCart(cartItem.product) }
                    .testTag("increase_qty_${cartItem.product.id}$testTagSuffix"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increase",
                    modifier = Modifier.size(12.dp),
                    tint = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}
