package com.arpit.fakecall.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallMissed
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhoneCallback
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arpit.fakecall.model.CallDirection
import com.arpit.fakecall.model.CallLogEntry
import com.arpit.fakecall.model.FakeContact
import com.arpit.fakecall.model.ScheduledCallInfo
import com.arpit.fakecall.ui.components.rememberUriImageBitmap
import com.arpit.fakecall.ui.theme.LocalDialerPalette
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeRecentsScreen(
    logs: List<CallLogEntry>,
    favourites: List<FakeContact>,
    scheduledCall: ScheduledCallInfo?,
    onOpenDrawer: () -> Unit,
    onAddFavourite: () -> Unit,
    onTriggerContactSheet: (FakeContact) -> Unit,
    onStartOutgoingFromLog: (CallLogEntry) -> Unit,
    onIncomingNowFromLog: (CallLogEntry) -> Unit,
    onScheduleFromLog: (CallLogEntry) -> Unit,
    onBlockFromLog: (CallLogEntry) -> Unit,
    onCancelScheduled: () -> Unit
) {
    val palette = LocalDialerPalette.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var favouritesExpanded by remember { mutableStateOf(true) }
    var expandedLogId by remember { mutableStateOf<String?>(null) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(scheduledCall) {
        while (scheduledCall != null) {
            nowMillis = System.currentTimeMillis()
            if (nowMillis >= scheduledCall.triggerAtMillis) break
            delay(500)
        }
    }

    val filters = listOf("All", "Missed", "Contacts", "Non-spam", "Spam")

    val filteredLogs = remember(logs, searchQuery, selectedFilter) {
        logs.filter { log ->
            val matchesQuery = searchQuery.isBlank() ||
                log.callerName.contains(searchQuery, ignoreCase = true) ||
                log.phoneNumber.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (selectedFilter) {
                "Missed" -> log.direction == CallDirection.MISSED
                "Spam" -> log.direction == CallDirection.BLOCKED || log.isSpam
                "Non-spam" -> log.direction != CallDirection.BLOCKED && !log.isSpam
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

    val groupedLogs = remember(filteredLogs) {
        val calNow = Calendar.getInstance()
        val todayDay = calNow.get(Calendar.DAY_OF_YEAR)
        val todayYear = calNow.get(Calendar.YEAR)

        filteredLogs.groupBy { entry ->
            val c = Calendar.getInstance().apply { timeInMillis = entry.timestampMillis }
            val d = c.get(Calendar.DAY_OF_YEAR)
            val y = c.get(Calendar.YEAR)
            when {
                y == todayYear && d == todayDay -> "Today"
                y == todayYear && d == todayDay - 1 -> "Yesterday"
                else -> "Older"
            }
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

        Spacer(modifier = Modifier.height(12.dp))

        if (scheduledCall != null && scheduledCall.triggerAtMillis > nowMillis) {
            val remainingSec = ((scheduledCall.triggerAtMillis - nowMillis) / 1000L).coerceAtLeast(1L)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.activePill,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Armed: ${scheduledCall.callerName}",
                            color = palette.activePillText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Ringing in ${remainingSec}s • Lock-screen ready",
                            color = palette.accent,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(onClick = onCancelScheduled, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cancel",
                            tint = palette.activePillText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEach { label ->
                val selected = selectedFilter == label
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) palette.activePill else Color.Transparent,
                    border = if (selected) null else BorderStroke(1.dp, palette.chipBorder),
                    modifier = Modifier.clickable { selectedFilter = label }
                ) {
                    Text(
                        text = label,
                        color = if (selected) palette.activePillText else palette.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { favouritesExpanded = !favouritesExpanded }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Favourites",
                        color = palette.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (favouritesExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(16.dp)
                    )
                }

                if (favouritesExpanded) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(favourites, key = { it.id }) { contact ->
                            FavouriteAvatarItem(
                                contact = contact,
                                onClick = { onTriggerContactSheet(contact) }
                            )
                        }
                        item {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(64.dp)
                                    .clickable { onAddFavourite() }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(palette.surfaceCard),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PersonAddAlt1,
                                        contentDescription = "Add",
                                        tint = palette.textPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Add", color = palette.textPrimary, fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            groupedLogs.forEach { (section, sectionLogs) ->
                item(key = "hdr_$section") {
                    Text(
                        text = section,
                        color = palette.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
                    )
                }

                itemsIndexed(sectionLogs, key = { _, it -> it.id }) { idx, log ->
                    val shape = segmentedCardShape(idx, sectionLogs.size)
                    val isExpanded = expandedLogId == log.id
                    CallLogCard(
                        entry = log,
                        shape = shape,
                        expanded = isExpanded,
                        onCardClick = { expandedLogId = if (isExpanded) null else log.id },
                        onCallIconClick = { onStartOutgoingFromLog(log) },
                        onIncomingNow = { onIncomingNowFromLog(log) },
                        onSchedule = { onScheduleFromLog(log) },
                        onBlock = { onBlockFromLog(log) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FavouriteAvatarItem(contact: FakeContact, onClick: () -> Unit) {
    val palette = LocalDialerPalette.current
    val photo = rememberUriImageBitmap(contact.callingCardPhotoUri, maxDim = 256)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(64.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(Color(contact.avatarColorHex)),
            contentAlignment = Alignment.Center
        ) {
            if (photo != null) {
                Image(
                    bitmap = photo,
                    contentDescription = contact.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = contact.name.firstOrNull()?.uppercase() ?: "?",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = contact.name,
            color = palette.textPrimary,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

fun segmentedCardShape(index: Int, total: Int): RoundedCornerShape {
    val big = 18.dp
    val small = 5.dp
    return when {
        total == 1 -> RoundedCornerShape(big)
        index == 0 -> RoundedCornerShape(topStart = big, topEnd = big, bottomStart = small, bottomEnd = small)
        index == total - 1 -> RoundedCornerShape(topStart = small, topEnd = small, bottomStart = big, bottomEnd = big)
        else -> RoundedCornerShape(small)
    }
}

@Composable
fun DialerSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onMenuClick: () -> Unit
) {
    val palette = LocalDialerPalette.current
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = palette.searchBar,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu",
                    tint = palette.textPrimary
                )
            }
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search contacts",
                        color = palette.textSecondary,
                        fontSize = 16.sp
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(color = palette.textPrimary, fontSize = 16.sp),
                    cursorBrush = SolidColor(palette.accent),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Voice",
                    tint = palette.textSecondary
                )
            }
        }
    }
}

@Composable
private fun CallLogCard(
    entry: CallLogEntry,
    shape: RoundedCornerShape,
    expanded: Boolean,
    onCardClick: () -> Unit,
    onCallIconClick: () -> Unit,
    onIncomingNow: () -> Unit,
    onSchedule: () -> Unit,
    onBlock: () -> Unit
) {
    val palette = LocalDialerPalette.current
    val photo = rememberUriImageBitmap(entry.callingCardPhotoUri, maxDim = 200)
    val timeText = remember(entry.timestampMillis) {
        SimpleDateFormat("EEE, h:mm a", Locale.getDefault()).format(Date(entry.timestampMillis))
    }

    Surface(
        shape = shape,
        color = palette.surfaceCard,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (entry.isSpam) Color(0xFFC5221F) else Color(entry.avatarColorHex)),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        entry.isSpam -> Icon(Icons.Default.Report, contentDescription = "Spam", tint = Color.White, modifier = Modifier.size(22.dp))
                        photo != null -> Image(bitmap = photo, contentDescription = entry.callerName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        entry.direction == CallDirection.BLOCKED -> Icon(Icons.Default.Block, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(20.dp))
                        entry.callerName.firstOrNull()?.isLetter() == true -> Text(entry.callerName.first().uppercase(), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        else -> Icon(Icons.Default.Person, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(22.dp))
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = entry.callerName,
                            color = if (entry.direction == CallDirection.MISSED || entry.isSpam) Color(0xFFF28B82) else palette.textPrimary,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (entry.isHd) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(3.dp),
                                color = Color.Transparent,
                                border = BorderStroke(1.dp, palette.textSecondary)
                            ) {
                                Text(
                                    text = "HD",
                                    color = palette.textSecondary,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val (arrowIcon, arrowTint) = when (entry.direction) {
                            CallDirection.MISSED -> Icons.AutoMirrored.Filled.CallMissed to Color(0xFFF28B82)
                            CallDirection.OUTGOING -> Icons.AutoMirrored.Filled.CallMade to palette.textSecondary
                            CallDirection.INCOMING -> Icons.AutoMirrored.Filled.CallReceived to palette.accent
                            CallDirection.BLOCKED -> Icons.AutoMirrored.Filled.CallMissed to Color(0xFFF28B82)
                        }
                        Icon(arrowIcon, contentDescription = null, tint = arrowTint, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        val durationPart = if (entry.durationSeconds > 0) {
                            " • %d:%02d".format(entry.durationSeconds / 60, entry.durationSeconds % 60)
                        } else ""
                        Text(
                            text = "${if (entry.isSpam) "Suspected spam" else entry.label} • $timeText$durationPart",
                            color = if (entry.isSpam) Color(0xFFF28B82) else palette.textSecondary,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(onClick = onCallIconClick) {
                    Icon(Icons.Default.Phone, contentDescription = "Call", tint = palette.textSecondary, modifier = Modifier.size(21.dp))
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column {
                    HorizontalDivider(color = palette.divider, thickness = 0.75.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        LogInlineAction(Icons.Default.PhoneCallback, "Ring Now", onIncomingNow)
                        LogInlineAction(Icons.Default.Schedule, "Schedule", onSchedule)
                        LogInlineAction(Icons.Default.Phone, "Call Back", onCallIconClick)
                        LogInlineAction(Icons.Default.Block, "Block", onBlock)
                    }
                }
            }
        }
    }
}

@Composable
private fun LogInlineAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    val palette = LocalDialerPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = palette.accent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, color = palette.textSecondary, fontSize = 11.sp)
    }
}
