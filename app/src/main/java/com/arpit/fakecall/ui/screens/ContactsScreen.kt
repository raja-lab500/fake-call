package com.arpit.fakecall.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material3.Icon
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arpit.fakecall.model.FakeContact
import com.arpit.fakecall.model.NameDisplayFormat
import com.arpit.fakecall.model.NameSortOrder
import com.arpit.fakecall.ui.components.rememberUriImageBitmap
import com.arpit.fakecall.ui.theme.LocalDialerPalette

@Composable
fun ContactsScreen(
    contacts: List<FakeContact>,
    sortOrder: NameSortOrder,
    nameFormat: NameDisplayFormat,
    onOpenDrawer: () -> Unit,
    onCreateContactClick: () -> Unit,
    onContactClick: (FakeContact) -> Unit
) {
    val palette = LocalDialerPalette.current
    var searchQuery by remember { mutableStateOf("") }

    val groupedContacts = remember(contacts, searchQuery, sortOrder, nameFormat) {
        contacts
            .filter {
                searchQuery.isBlank() ||
                    it.name.contains(searchQuery, ignoreCase = true) ||
                    it.phoneNumber.contains(searchQuery, ignoreCase = true)
            }
            .sortedBy { it.sortKey(sortOrder) }
            .groupBy { contact ->
                val ch = contact.sortKey(sortOrder).firstOrNull()?.uppercaseChar()
                if (ch != null && ch.isLetter()) ch.toString() else "#"
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = 14.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        DialerSearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            onMenuClick = onOpenDrawer
        )

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = palette.activePill,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clickable { onCreateContactClick() }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = Icons.Default.PersonAddAlt1,
                    contentDescription = null,
                    tint = palette.activePillText,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Create new contact",
                    color = palette.activePillText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            groupedContacts.forEach { (letter, group) ->
                item(key = "hdr_$letter") {
                    Text(
                        text = letter,
                        color = palette.accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 10.dp, top = 10.dp, bottom = 6.dp)
                    )
                }
                itemsIndexed(group, key = { _, it -> it.id }) { idx, contact ->
                    ContactRowCard(
                        contact = contact,
                        displayName = contact.formattedName(nameFormat),
                        shape = segmentedCardShape(idx, group.size),
                        onClick = { onContactClick(contact) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ContactRowCard(
    contact: FakeContact,
    displayName: String,
    shape: RoundedCornerShape,
    onClick: () -> Unit
) {
    val palette = LocalDialerPalette.current
    val photo = rememberUriImageBitmap(contact.callingCardPhotoUri, maxDim = 200)

    Surface(
        shape = shape,
        color = palette.surfaceCard,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(contact.avatarColorHex)),
                contentAlignment = Alignment.Center
            ) {
                if (photo != null) {
                    Image(bitmap = photo, contentDescription = displayName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Text(displayName.firstOrNull()?.uppercase() ?: "?", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(displayName, color = palette.textPrimary, fontSize = 16.sp)
                Text("${contact.label} • ${contact.phoneNumber}", color = palette.textSecondary, fontSize = 12.sp)
            }
            if (contact.callingCardPhotoUri != null) {
                Icon(Icons.Default.Badge, contentDescription = "Calling Card", tint = palette.accent, modifier = Modifier.size(18.dp))
            }
        }
    }
}
