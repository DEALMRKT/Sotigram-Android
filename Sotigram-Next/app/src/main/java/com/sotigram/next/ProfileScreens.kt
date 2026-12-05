package com.sotigram.next

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

private val ProfileInk = Color(0xFFF3F4FF)
private val ProfileMuted = Color(0xFF9295B4)
private val ProfileBlue = Color(0xFF8A91FF)

@Composable
fun UserProfilePage(
    api: SupabaseApi,
    user: UserItem,
    currentUserId: String,
    onBack: () -> Unit,
    onCall: (Boolean) -> Unit
) {
    val own = user.id == currentUserId
    val scope = rememberCoroutineScope()
    var gifts by remember { mutableStateOf(emptyList<JSONObject>()) }
    var role by remember { mutableStateOf("user") }
    var overview by remember { mutableStateOf(JSONObject()) }
    var balance by remember { mutableStateOf(0L) }
    var busyGift by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf("") }
    var adminOpen by remember { mutableStateOf(false) }
    var adminUsers by remember { mutableStateOf(emptyList<JSONObject>()) }
    var adminReports by remember { mutableStateOf(emptyList<JSONObject>()) }
    var adminBusy by remember { mutableStateOf(false) }
    var adminSearch by remember { mutableStateOf("") }
    var adminAudit by remember { mutableStateOf(emptyList<JSONObject>()) }

    suspend fun refresh() {
        val all = withContext(Dispatchers.IO) { api.myGifts() }
        gifts = (0 until all.length()).map { all.getJSONObject(it) }
            .filter { it.optString("recipient_username") == user.username }
        if (own) {
            role = withContext(Dispatchers.IO) { api.myRole() }
            balance = withContext(Dispatchers.IO) { api.walletBalance() }
            if (role == "owner") {
                overview = withContext(Dispatchers.IO) { api.ownerOverview() }
            }
        }
    }

    LaunchedEffect(user.id) {
        try { refresh() } catch (e: Exception) { notice = e.message ?: "Не удалось загрузить профиль" }
    }

    Scaffold(
        containerColor = Color(0xFF121326),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(Color(0xFF121326)).padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = ProfileInk) }
                Text(if (own) "Мой профиль" else "Профиль", color = ProfileInk, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { notice = "Поиск по профилю скоро появится" }) { Icon(Icons.Default.Search, null, tint = ProfileBlue) }
                IconButton(onClick = { notice = "Настройки уведомлений профиля" }) { Icon(Icons.Default.Notifications, null, tint = ProfileBlue) }
                IconButton(onClick = { notice = "Дополнительные действия" }) { Icon(Icons.Default.MoreHoriz, null, tint = ProfileBlue) }
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(142.dp).clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFF6677FF), Color(0xFF9A65FF), Color(0xFF333B78)))).padding(5.dp)
                            .clip(CircleShape).background(Color(0xFF202139)).padding(5.dp)
                            .clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFFEBF3FF), Color(0xFFE2F8F0)))),
                            contentAlignment = Alignment.Center
                    ) {
                        Text(user.displayName.take(1).uppercase(), color = ProfileBlue, fontSize = 54.sp, fontWeight = FontWeight.Light)
                    }
                    Spacer(Modifier.height(15.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(user.displayName.ifBlank { user.username }, color = Color.Black, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(6.dp))
                        Text("★", color = ProfileBlue, fontSize = 26.sp)
                    }
                    Text(if (own) "В сети" else "YANKYZZ", color = ProfileMuted, fontSize = 16.sp)
                    Spacer(Modifier.height(20.dp))
                    if (!own) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ProfileAction(Icons.Default.Call, "Звонок", Modifier.weight(1f)) { onCall(false) }
                            ProfileAction(Icons.Default.Notifications, "Звук", Modifier.weight(1f)) { notice = "Уведомления этого пользователя" }
                            ProfileAction(Icons.Default.Search, "Поиск", Modifier.weight(1f)) { notice = "Поиск по переписке доступен из чата" }
                            ProfileAction(Icons.Default.MoreHoriz, "Ещё", Modifier.weight(1f)) { notice = "Дополнительные действия" }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = { onCall(true) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                            Icon(Icons.Default.Videocam, null); Spacer(Modifier.width(8.dp)); Text("Видеозвонок")
                        }
                    }
                }
            }
            item {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Color(0xFF202139)).padding(18.dp)) {
                    Text("ИМЯ ПОЛЬЗОВАТЕЛЯ", color = ProfileMuted, fontSize = 11.sp, letterSpacing = 1.sp)
                    Text("@${user.username}", color = ProfileBlue, fontSize = 21.sp)
                    Spacer(Modifier.height(15.dp))
                    HorizontalDivider(color = Color(0xFF383A58))
                    Spacer(Modifier.height(15.dp))
                    Text("О СЕБЕ", color = ProfileMuted, fontSize = 11.sp, letterSpacing = 1.sp)
                    Text("Пользователь YANKYZZ", color = ProfileInk, fontSize = 17.sp)
                    Spacer(Modifier.height(15.dp))
                    HorizontalDivider(color = Color(0xFFE8E9EE))
                    Spacer(Modifier.height(15.dp))
                    Text("КОЛЛЕКЦИОННЫЙ НОМЕР", color = ProfileMuted, fontSize = 11.sp, letterSpacing = 1.sp)
                    Text(user.collectionNumber.ifBlank { "YK-${user.id.replace("-", "").take(8).uppercase()}" }, color = ProfileBlue, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    if (own) {
                        Spacer(Modifier.height(15.dp))
                        Text("⭐  $balance Stars", color = ProfileInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Подарки", color = ProfileInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Text("${gifts.size}", color = ProfileMuted, fontSize = 14.sp)
                }
            }
            if (gifts.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color(0xFF202139)).padding(26.dp), contentAlignment = Alignment.Center) {
                        Text("Подарков пока нет", color = ProfileMuted, fontSize = 14.sp)
                    }
                }
            } else {
                items(gifts, key = { it.optString("id") }) { gift ->
                    val sold = !gift.isNull("resold_at")
                    val value = gift.optLong("resale_value").takeIf { it > 0 } ?: (gift.optLong("price_stars") * 70 / 100).coerceAtLeast(1)
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF9DC45D), Color(0xFF62A27A))))
                            .padding(17.dp)
                    ) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(gift.optString("emoji", "🎁"), fontSize = 76.sp)
                        }
                        Text(gift.optString("title", "Подарок"), color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Text("От @${gift.optString("sender_username")}  •  ${gift.optLong("price_stars")} Stars", color = Color.White.copy(alpha = .9f), fontSize = 12.sp)
                        if (sold) {
                            Spacer(Modifier.height(10.dp))
                            Text("Подарок продан", color = Color.White, fontWeight = FontWeight.Bold)
                        } else if (own) {
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    busyGift = gift.optString("id")
                                    scope.launch {
                                        try {
                                            withContext(Dispatchers.IO) { api.sellGift(busyGift) }
                                            refresh()
                                            notice = "Подарок продан. Начислено $value Stars"
                                        } catch (e: Exception) { notice = e.message ?: "Не удалось продать подарок" }
                                        finally { busyGift = "" }
                                    }
                                },
                                enabled = busyGift.isBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3D8758), contentColor = Color.White),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(if (busyGift == gift.optString("id")) "Продаём…" else "Продать за $value ⭐")
                            }
                        }
                    }
                }
            }
            if (own && role in listOf("owner", "admin", "moderator")) {
                item {
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp)).background(Color(0xFF101D37)).padding(18.dp)) {
                        Text("YANKYZZ CONTROL", color = Color(0xFF91A9FF), fontSize = 11.sp, letterSpacing = 1.5.sp)
                        Text("Панель владельца", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AdminMetric("Пользователи", overview.optLong("users"), Modifier.weight(1f))
                            AdminMetric("Чаты", overview.optLong("chats"), Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AdminMetric("Сообщения", overview.optLong("messages"), Modifier.weight(1f))
                            AdminMetric("Жалобы", overview.optLong("open_reports"), Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Администраторов: ${overview.optLong("admins")}", color = Color(0xFFB8C6E4), fontSize = 13.sp)
                        Text("Защищённая статистика из Supabase", color = Color(0xFF8D9AB5), fontSize = 11.sp)
                        if (role == "owner") {
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = {
                                adminBusy = true
                                scope.launch {
                                    try { val rows = withContext(Dispatchers.IO) { api.ownerUsers() }; adminUsers = (0 until rows.length()).map { rows.getJSONObject(it) }; val reports = withContext(Dispatchers.IO) { api.ownerReports() }; adminReports = (0 until reports.length()).map { reports.getJSONObject(it) }; val audit = withContext(Dispatchers.IO) { api.ownerAudit(30) }; adminAudit = (0 until audit.length()).map { audit.getJSONObject(it) }; adminOpen = true }
                                    catch (e: Exception) { notice = e.message ?: "Не удалось открыть управление" }
                                    finally { adminBusy = false }
                                }
                            }, enabled = !adminBusy, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5479F6)), shape = RoundedCornerShape(14.dp)) {
                                Text(if (adminBusy) "Загрузка…" else "Управление пользователями и Stars")
                            }
                        }
                    }
                }
            }
            if (notice.isNotBlank()) item {
                TextButton(onClick = { notice = "" }) { Text(notice, color = ProfileBlue) }
            }
        }
    }
    if (adminOpen) {
        AlertDialog(
            onDismissRequest = { adminOpen = false },
            title = { Text("YANKYZZ • Центр управления", color = ProfileInk, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Пользователи • роли • блокировки", color = ProfileMuted, fontSize = 12.sp)
                    OutlinedTextField(value = adminSearch, onValueChange = { adminSearch = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Поиск по @username") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AdminMetric("Всего", adminUsers.size.toLong(), Modifier.weight(1f))
                        AdminMetric("Баны", adminUsers.count { it.optBoolean("banned") }.toLong(), Modifier.weight(1f))
                    }
                    LazyColumn(Modifier.heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        items(adminUsers.filter { adminSearch.isBlank() || it.optString("username").contains(adminSearch.removePrefix("@"), true) || it.optString("display_name").contains(adminSearch, true) }, key = { it.optString("id") }) { entry ->
                            val uid = entry.optString("id"); val username = entry.optString("username"); val roles = entry.optJSONArray("roles")
                            val admin = (0 until (roles?.length() ?: 0)).any { roles?.optString(it) == "admin" }
                            val mod = (0 until (roles?.length() ?: 0)).any { roles?.optString(it) == "moderator" }
                            val banned = entry.optBoolean("banned")
                            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF292B49)).padding(10.dp)) {
                                Text(entry.optString("display_name", username), color = ProfileInk, fontWeight = FontWeight.Bold)
                                Text("@$username • ${entry.optLong("balance")} ⭐", color = ProfileMuted, fontSize = 12.sp)
                                Text((if (admin) "Администратор" else if (mod) "Модератор" else "Пользователь") + if (banned) " • ЗАБЛОКИРОВАН" else "", color = if (banned) Color(0xFFFF777F) else ProfileBlue, fontSize = 11.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    TextButton(onClick = { scope.launch { try { withContext(Dispatchers.IO) { api.ownerAdjustStars(uid, 100, "Выдано из панели владельца") }; val rows = withContext(Dispatchers.IO) { api.ownerUsers() }; adminUsers = (0 until rows.length()).map { rows.getJSONObject(it) }; notice = "+100 Stars: @$username" } catch (e: Exception) { notice = e.message ?: "Ошибка Stars" } } }) { Text("+100 ⭐") }
                                    if (!admin) TextButton(onClick = { scope.launch { try { withContext(Dispatchers.IO) { api.ownerSetRole(uid, "admin") }; val rows = withContext(Dispatchers.IO) { api.ownerUsers() }; adminUsers = (0 until rows.length()).map { rows.getJSONObject(it) }; notice = "@$username назначен администратором" } catch (e: Exception) { notice = e.message ?: "Ошибка роли" } } }) { Text("Выдать админку") }
                                    else TextButton(onClick = { scope.launch { try { withContext(Dispatchers.IO) { api.ownerRemoveRole(uid, "admin") }; val rows = withContext(Dispatchers.IO) { api.ownerUsers() }; adminUsers = (0 until rows.length()).map { rows.getJSONObject(it) }; notice = "Админка снята: @$username" } catch (e: Exception) { notice = e.message ?: "Ошибка роли" } } }) { Text("Снять админку") }
                                    if (!mod) TextButton(onClick = { scope.launch { try { withContext(Dispatchers.IO) { api.ownerSetRole(uid, "moderator") }; val rows = withContext(Dispatchers.IO) { api.ownerUsers() }; adminUsers = (0 until rows.length()).map { rows.getJSONObject(it) }; notice = "@$username назначен модератором" } catch (e: Exception) { notice = e.message ?: "Ошибка роли" } } }) { Text("Модер") }
                                    else TextButton(onClick = { scope.launch { try { withContext(Dispatchers.IO) { api.ownerRemoveRole(uid, "moderator") }; val rows = withContext(Dispatchers.IO) { api.ownerUsers() }; adminUsers = (0 until rows.length()).map { rows.getJSONObject(it) }; notice = "Роль модератора снята: @$username" } catch (e: Exception) { notice = e.message ?: "Ошибка роли" } } }) { Text("Снять модер") }
                                }
                                TextButton(onClick = { scope.launch { try { if (banned) withContext(Dispatchers.IO) { api.ownerUnbanUser(uid) } else withContext(Dispatchers.IO) { api.ownerBanUser(uid, "Блокировка владельцем", 0) }; val rows = withContext(Dispatchers.IO) { api.ownerUsers() }; adminUsers = (0 until rows.length()).map { rows.getJSONObject(it) }; val audit = withContext(Dispatchers.IO) { api.ownerAudit(30) }; adminAudit = (0 until audit.length()).map { audit.getJSONObject(it) }; notice = if (banned) "@$username разблокирован" else "@$username заблокирован" } catch (e: Exception) { notice = e.message ?: "Ошибка блокировки" } } }) { Text(if (banned) "Разблокировать" else "Заблокировать", color = if (banned) Color(0xFF79D9A5) else Color(0xFFFF777F)) }
                            }
                        }
                    }
                    HorizontalDivider(color = Color(0xFF414463))
                    Text("Жалобы", color = ProfileInk, fontWeight = FontWeight.Bold)
                    LazyColumn(Modifier.heightIn(max = 130.dp)) {
                        items(adminReports.filter { it.optString("status") in listOf("open", "reviewing") }, key = { it.optString("id") }) { report ->
                            Column(Modifier.fillMaxWidth().padding(4.dp)) {
                                Text(report.optString("reason"), color = ProfileInk)
                                Text("@${report.optString("reporter_username")} → @${report.optString("target_username")}", color = ProfileMuted, fontSize = 11.sp)
                                Row {
                                    TextButton(onClick = { scope.launch { try { withContext(Dispatchers.IO) { api.ownerUpdateReport(report.optString("id"), "reviewing") }; val rs = withContext(Dispatchers.IO) { api.ownerReports() }; adminReports = (0 until rs.length()).map { rs.getJSONObject(it) } } catch (e: Exception) { notice = e.message ?: "Ошибка жалобы" } } }) { Text("В работу") }
                                    TextButton(onClick = { scope.launch { try { withContext(Dispatchers.IO) { api.ownerUpdateReport(report.optString("id"), "resolved") }; val rs = withContext(Dispatchers.IO) { api.ownerReports() }; adminReports = (0 until rs.length()).map { rs.getJSONObject(it) } } catch (e: Exception) { notice = e.message ?: "Ошибка жалобы" } } }) { Text("Закрыть") }
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = Color(0xFF414463))
                    Text("Журнал действий", color = ProfileInk, fontWeight = FontWeight.Bold)
                    LazyColumn(Modifier.heightIn(max = 100.dp)) { items(adminAudit, key = { it.optString("id") }) { log -> Text("${log.optString("action")} • @${log.optString("target_username")}", color = ProfileMuted, fontSize = 11.sp) } }
                }
            },
            confirmButton = { TextButton(onClick = { adminOpen = false; adminSearch = "" }) { Text("Закрыть") } }
        )
    }
}

@Composable
private fun ProfileAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier.clip(RoundedCornerShape(19.dp)).background(Color(0xFF202139)).clickable(onClick = onClick).padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = ProfileBlue, modifier = Modifier.size(25.dp))
        Spacer(Modifier.height(6.dp))
        Text(label, color = ProfileBlue, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun AdminMetric(label: String, value: Long, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(15.dp)).background(Color(0xFF1E3156)).padding(12.dp)) {
        Text(value.toString(), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color(0xFFB8C6E4), fontSize = 11.sp)
    }
}

@Composable
fun GiftChatCard(gift: JSONObject, currentUsername: String) {
    val mine = gift.optString("sender_username") == currentUsername
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
        Column(
            Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(25.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF91B64F), Color(0xFF5C9B72))))
                .padding(16.dp)
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Text(gift.optString("emoji", "🎁"), fontSize = 66.sp) }
            Text("Подарок", color = Color.White.copy(alpha = .9f), fontSize = 12.sp)
            Text(gift.optString("title", "Подарок"), color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(
                if (mine) "Вы отправили этот подарок" else "@${gift.optString("sender_username")} отправил(а) вам подарок",
                color = Color.White, fontSize = 12.sp
            )
            Text("${gift.optLong("price_stars")} ⭐", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}
