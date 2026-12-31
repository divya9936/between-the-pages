package com.betweenpages.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

private val Ink = Color(0xFF302820)
private val Paper = Color(0xFFFAF6EE)
private val Muted = Color(0xFF817466)
private val Terracotta = Color(0xFFB86F50)
private val Sage = Color(0xFF788C72)
private val Wood = Color(0xFF9A603B)
private val WoodLight = Color(0xFFC28A58)
private val WoodShadow = Color(0xFF70452F)
private val ShelfInterior = Color(0xFF382E25)
private val Satoshi = FontFamily(
    Font(R.font.satoshi_regular, FontWeight.Normal),
    Font(R.font.satoshi_medium, FontWeight.Medium),
    Font(R.font.satoshi_bold, FontWeight.Bold)
)
private val CoverColors = listOf(
    Color(0xFF607C71), Color(0xFFB96F53), Color(0xFF6D7592),
    Color(0xFFB99A5C), Color(0xFF8B6878), Color(0xFF54778A)
)

private enum class Shelf(val label: String) {
    TO_READ("To read"), READING("Currently reading"), READ("Read"), WISHLIST("Wishlist")
}

private data class Book(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val author: String,
    val shelf: Shelf = Shelf.TO_READ,
    val progress: Int = 0,
    val finishedOn: String = "",
    val rating: Int = 0,
    val isbn: String = "",
    val coverUrl: String = ""
)

private enum class Destination(val label: String) {
    HOME("Home"), LIBRARY("Library"), CALENDAR("Calendar"), FRIENDS("Friends"), STYLE("My shelf")
}

private class BookStore(context: Context) {
    private val prefs = context.getSharedPreferences("between_pages", Context.MODE_PRIVATE)

    fun loadBooks(): List<Book> {
        val stored = prefs.getString("books", null) ?: return starterBooks().also(::saveBooks)
        return runCatching {
            val array = JSONArray(stored)
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                val title = item.optString("title")
                val storedIsbn = item.optString("isbn", "")
                val isbn = storedIsbn.ifBlank {
                    mapOf(
                        "The Midnight Library" to "9780525559474",
                        "Braiding Sweetgrass" to "9781578052385",
                        "The Creative Act" to "9780593652886",
                        "Small Things Like These" to "9780802158741"
                    )[title].orEmpty()
                }
                val storedCover = item.optString("coverUrl", "")
                val coverUrl = storedCover.ifBlank {
                    if (isbn.isNotBlank()) "https://covers.openlibrary.org/b/isbn/$isbn-L.jpg" else ""
                }
                Book(
                    id = item.optString("id", UUID.randomUUID().toString()),
                    title = title, author = item.optString("author"),
                    shelf = runCatching { Shelf.valueOf(item.optString("shelf")) }.getOrDefault(Shelf.TO_READ),
                    progress = item.optInt("progress", 0), finishedOn = item.optString("finishedOn"),
                    rating = item.optInt("rating", 0), isbn = isbn, coverUrl = coverUrl
                )
            }
        }.getOrElse { starterBooks() }
    }

    fun saveBooks(books: List<Book>) {
        val array = JSONArray()
        books.forEach { book ->
            array.put(JSONObject().apply {
                put("id", book.id); put("title", book.title); put("author", book.author)
                put("shelf", book.shelf.name); put("progress", book.progress)
                put("finishedOn", book.finishedOn); put("rating", book.rating)
                put("isbn", book.isbn); put("coverUrl", book.coverUrl)
            })
        }
        prefs.edit().putString("books", array.toString()).apply()
    }

    fun bool(key: String, default: Boolean = false) = prefs.getBoolean(key, default)
    fun putBool(key: String, value: Boolean) = prefs.edit().putBoolean(key, value).apply()
    fun string(key: String, default: String) = prefs.getString(key, default) ?: default
    fun putString(key: String, value: String) = prefs.edit().putString(key, value).apply()

    private fun starterBooks(): List<Book> = listOf(
        Book(title = "The Midnight Library", author = "Matt Haig", shelf = Shelf.READING, progress = 42,
            isbn = "9780525559474", coverUrl = "https://covers.openlibrary.org/b/isbn/9780525559474-L.jpg"),
        Book(title = "Braiding Sweetgrass", author = "Robin Wall Kimmerer", shelf = Shelf.TO_READ,
            isbn = "9781578052385", coverUrl = "https://covers.openlibrary.org/b/isbn/9781578052385-L.jpg"),
        Book(title = "The Creative Act", author = "Rick Rubin", shelf = Shelf.WISHLIST,
            isbn = "9780593652886", coverUrl = "https://covers.openlibrary.org/b/isbn/9780593652886-L.jpg"),
        Book(title = "Small Things Like These", author = "Claire Keegan", shelf = Shelf.READ,
            progress = 100, finishedOn = LocalDate.now().minusDays(2).toString(), rating = 5,
            isbn = "9780802158741", coverUrl = "https://covers.openlibrary.org/b/isbn/9780802158741-L.jpg")
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createReadingChannel()
        setContent { BetweenThePagesApp(BookStore(this)) }
    }

    private fun createReadingChannel() {
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            val channel = android.app.NotificationChannel(
                "reading_time", "Reading time", android.app.NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "A gentle reminder to make time for your book" }
            getSystemService(android.app.NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}

@Composable
private fun BetweenThePagesApp(store: BookStore) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val books = remember { mutableStateListOf<Book>().apply { addAll(store.loadBooks()) } }
    var destination by remember { mutableStateOf(Destination.HOME) }
    var selectedShelf by remember { mutableStateOf(Shelf.TO_READ) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingBook by remember { mutableStateOf<Book?>(null) }
    var reminderEnabled by remember { mutableStateOf(store.bool("reminder", false)) }
    var wallChoice by remember { mutableIntStateOf(store.string("wall", "Linen").let { listOf("Linen", "Sage", "Clay", "Dusk").indexOf(it).coerceAtLeast(0) }) }
    var lightEnabled by remember { mutableStateOf(store.bool("light", true)) }
    var decorChoice by remember { mutableIntStateOf(store.string("decor", "Plants").let { listOf("Plants", "Art prints", "Minimal").indexOf(it).coerceAtLeast(0) }) }
    val requestPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        reminderEnabled = granted
        store.putBool("reminder", granted)
        if (granted) context.scheduleReminder() else context.cancelReminder()
    }
    val setReminder: (Boolean) -> Unit = { enabled ->
        if (enabled && android.os.Build.VERSION.SDK_INT >= 33) {
            requestPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        } else {
            reminderEnabled = enabled
            store.putBool("reminder", enabled)
            if (enabled) context.scheduleReminder() else context.cancelReminder()
        }
    }
    val persist: () -> Unit = { store.saveBooks(books.toList()) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Terracotta, onPrimary = Color.White, secondary = Sage, background = Paper,
            surface = Color(0xFFFFFCF7), onSurface = Ink, onBackground = Ink,
            surfaceVariant = Color(0xFFEFE8DC), outline = Color(0xFFD9CDBE)
        ),
        typography = androidx.compose.material3.Typography(defaultFontFamily = Satoshi)
    ) {
        Scaffold(
            containerColor = Paper,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFFFFFCF7)) {
                    Destination.entries.forEach { item ->
                        val icon = when (item) {
                            Destination.HOME -> Icons.Default.Home
                            Destination.LIBRARY -> Icons.Default.Bookmark
                            Destination.CALENDAR -> Icons.Default.CalendarMonth
                            Destination.FRIENDS -> Icons.Default.Groups
                            Destination.STYLE -> Icons.Default.Palette
                        }
                        NavigationBarItem(
                            selected = destination == item,
                            onClick = { destination = item },
                            icon = { Icon(icon, contentDescription = item.label) },
                            label = { Text(item.label, fontSize = 10.sp) }
                        )
                    }
                }
            },
            floatingActionButton = {
                if (destination == Destination.HOME || destination == Destination.LIBRARY) {
                    FloatingActionButton(onClick = { editingBook = null; showAddDialog = true }, containerColor = Terracotta, contentColor = Color.White) {
                        Icon(Icons.Default.Add, contentDescription = "Add a book")
                    }
                }
            }
        ) { padding ->
            when (destination) {
                Destination.HOME -> HomeScreen(books, reminderEnabled, { destination = Destination.LIBRARY }, { destination = Destination.CALENDAR }, setReminder)
                Destination.LIBRARY -> LibraryScreen(books, selectedShelf, { selectedShelf = it }, { editingBook = it; showAddDialog = true }, { book, direction ->
                    val shelfIndices = books.indices.filter { books[it].shelf == book.shelf }
                    val position = shelfIndices.indexOfFirst { books[it].id == book.id }
                    val targetPosition = position + direction
                    if (position >= 0 && targetPosition in shelfIndices.indices) {
                        val from = shelfIndices[position]
                        val to = shelfIndices[targetPosition]
                        val moved = books.removeAt(from)
                        books.add(to, moved)
                        persist()
                    }
                })
                Destination.CALENDAR -> ReadingCalendar(books)
                Destination.FRIENDS -> FriendsScreen(store)
                Destination.STYLE -> StyleScreen(
                    books,
                    wallChoice, { wallChoice = it; store.putString("wall", listOf("Linen", "Sage", "Clay", "Dusk")[it]) },
                    lightEnabled, { lightEnabled = it; store.putBool("light", it) },
                    decorChoice, { decorChoice = it; store.putString("decor", listOf("Plants", "Art prints", "Minimal")[it]) },
                    reminderEnabled, setReminder
                )
            }
            if (showAddDialog) {
                BookDialog(
                    initial = editingBook,
                    onDismiss = { showAddDialog = false; editingBook = null },
                    onSave = { updated ->
                        val index = books.indexOfFirst { it.id == updated.id }
                        if (index >= 0) books[index] = updated else books.add(0, updated)
                        persist(); showAddDialog = false; editingBook = null
                    },
                    onDelete = { book -> books.removeAll { it.id == book.id }; persist(); showAddDialog = false; editingBook = null }
                )
            }
        }
    }
}

@Composable
private fun PageHeader(eyebrow: String, title: String, trailing: String? = null) {
    Column(Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(eyebrow.uppercase(), color = Muted, fontSize = 11.sp, letterSpacing = 1.7.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            trailing?.let { Text(it, color = Muted, fontSize = 12.sp) }
        }
        Spacer(Modifier.height(5.dp))
        Text(title, fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold, color = Ink)
    }
}

@Composable
private fun HomeScreen(books: List<Book>, reminder: Boolean, openLibrary: () -> Unit, openCalendar: () -> Unit, setReminder: (Boolean) -> Unit) {
    val currentlyReading = books.firstOrNull { it.shelf == Shelf.READING }
    val readCount = books.count { it.shelf == Shelf.READ }
    val finishedDays = books.filter { it.shelf == Shelf.READ && it.finishedOn.isNotBlank() }
        .mapNotNull { runCatching { LocalDate.parse(it.finishedOn) }.getOrNull() }.toSet()
    var streak = 0
    var streakDay = if (LocalDate.now() in finishedDays) LocalDate.now() else LocalDate.now().minusDays(1)
    while (streakDay in finishedDays) { streak++; streakDay = streakDay.minusDays(1) }
    LazyColumn(contentPadding = PaddingValues(start = 22.dp, top = 28.dp, end = 22.dp, bottom = 100.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            PageHeader("Your quiet corner", "Between the pages", "✦ $readCount read")
            Text("A little space for every story.", color = Muted, fontSize = 15.sp)
        }
        item {
            Text("PICK UP WHERE YOU LEFT OFF", fontSize = 11.sp, letterSpacing = 1.4.sp, color = Muted, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp, bottom = 9.dp))
            if (currentlyReading != null) ReadingCard(currentlyReading, onClick = openLibrary)
            else EmptyCard("Your next chapter starts here", "Choose a book to start reading.", openLibrary)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("FINISHED", readCount.toString(), "books this year", Icons.Default.Bookmark, Modifier.weight(1f))
                StatCard("READING STREAK", "$streak", "days in a row", Icons.Default.LocalFireDepartment, Modifier.weight(1f))
            }
        }
        item {
            SectionHeading("Your shelves", "View all", openLibrary)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Shelf.entries.forEach { shelf ->
                    val count = books.count { it.shelf == shelf }
                    ShelfMiniCard(shelf.label, count, shelfColor(shelf), Modifier.width(150.dp), openLibrary)
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE7DB)), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = openCalendar)) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("A year in stories", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Text("See the covers you finished, month by month.", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp))
                    }
                    Icon(Icons.Default.CalendarMonth, null, tint = Terracotta, modifier = Modifier.size(28.dp))
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF2E7DC)), shape = RoundedCornerShape(20.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.NotificationsActive, null, tint = Terracotta)
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text("A moment to read", fontWeight = FontWeight.SemiBold)
                        Text(if (reminder) "Daily reminder is on · 8:00 pm" else "A gentle daily reading reminder", color = Muted, fontSize = 12.sp)
                    }
                    Switch(checked = reminder, onCheckedChange = setReminder)
                }
            }
        }
    }
}

@Composable
private fun ReadingCard(book: Book, onClick: () -> Unit) {
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE9E5D9)), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            BookCover(book, Modifier.width(82.dp).height(118.dp))
            Column(Modifier.weight(1f).padding(start = 16.dp)) {
                Text("CURRENTLY READING", color = Sage, letterSpacing = 1.sp, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(book.title, fontSize = 19.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 7.dp))
                Text(book.author, color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 3.dp))
                Spacer(Modifier.height(14.dp))
                androidx.compose.material3.LinearProgressIndicator(progress = { book.progress / 100f }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = Sage, trackColor = Color(0xFFD1D0C4))
                Text("${book.progress}% through", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}

@Composable
private fun BookCover(book: Book, modifier: Modifier = Modifier) {
    val coverUrl = book.coverUrl.ifBlank {
        book.isbn.trim().takeIf { it.isNotBlank() }
            ?.let { "https://covers.openlibrary.org/b/isbn/$it-L.jpg" }
            ?: "https://covers.openlibrary.org/b/title/${URLEncoder.encode(book.title.trim(), "UTF-8")}-L.jpg"
    }
    val color = CoverColors[(book.title.hashCode().ushr(1) % CoverColors.size)]

    Box(modifier.clip(RoundedCornerShape(9.dp)).background(color), contentAlignment = Alignment.Center) {
        if (coverUrl.isNotBlank()) {
            SubcomposeAsyncImage(
                model = coverUrl,
                contentDescription = "Cover of ${book.title}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                error = {
                    Column(Modifier.fillMaxSize().background(color).padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Box(Modifier.width(24.dp).height(1.dp).background(Color.White.copy(alpha = .65f)))
                        Spacer(Modifier.height(9.dp))
                        Text(book.title, color = Color.White, fontSize = 11.sp, lineHeight = 13.sp, fontWeight = FontWeight.Bold, maxLines = 4)
                        Spacer(Modifier.height(7.dp))
                        Text(book.author, color = Color.White.copy(alpha = .84f), fontSize = 8.sp, lineHeight = 10.sp, maxLines = 2)
                    }
                }
            )
        } else {
            Column(Modifier.padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Box(Modifier.width(24.dp).height(1.dp).background(Color.White.copy(alpha = .65f)))
                Spacer(Modifier.height(9.dp))
                Text(book.title, color = Color.White, fontSize = 11.sp, lineHeight = 13.sp, fontWeight = FontWeight.Bold, maxLines = 4)
                Spacer(Modifier.height(7.dp))
                Text(book.author, color = Color.White.copy(alpha = .84f), fontSize = 8.sp, lineHeight = 10.sp, maxLines = 2)
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, detail: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF7))) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = Terracotta, modifier = Modifier.size(16.dp))
                Text(label, color = Muted, fontSize = 9.sp, letterSpacing = .8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp))
            }
            Text(value, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp))
            Text(detail, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SectionHeading(title: String, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        TextButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 6.dp)) { Text(action, color = Terracotta) }
    }
}

@Composable
private fun ShelfMiniCard(title: String, count: Int, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier.clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = color), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(15.dp)) {
            Icon(Icons.Default.Bookmark, null, tint = Color.White, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(18.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text("$count ${if (count == 1) "book" else "books"}", color = Color.White.copy(alpha = .8f), fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp))
        }
    }
}

@Composable
private fun EmptyCard(title: String, body: String, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Color(0xFFE9E5D9)), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(20.dp)) { Text(title, fontWeight = FontWeight.SemiBold); Text(body, color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp)) }
    }
}

@Composable
private fun LibraryScreen(books: List<Book>, selected: Shelf, onSelect: (Shelf) -> Unit, onBookClick: (Book) -> Unit, onMove: (Book, Int) -> Unit) {
    val shown = books.filter { it.shelf == selected }
    val rows = shown.chunked(8)
    var arranging by remember { mutableStateOf(false) }

    LazyColumn(contentPadding = PaddingValues(start = 22.dp, top = 28.dp, end = 22.dp, bottom = 100.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { BookcaseHeader(selected.label, shown.size, books.size) }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Shelf.entries.forEach { shelf ->
                    FilterChip(selected = selected == shelf, onClick = { onSelect(shelf) }, label = { Text("${shelf.label} · ${books.count { it.shelf == shelf }}") })
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF5EFE4)), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if (arranging) "Arrange mode" else "Your shelf", fontWeight = FontWeight.SemiBold)
                        Text(if (arranging) "Use ← and → to move books" else "Tap a book to edit it", color = Muted, fontSize = 12.sp)
                    }
                    TextButton(onClick = { arranging = !arranging }) { Text(if (arranging) "Done" else "Arrange") }
                }
            }
        }
        if (shown.isEmpty()) item { EmptyCard("This shelf is waiting", "Add a title and it will find a home here.") {} }
        items(rows, key = { row -> row.joinToString("-") { it.id } }) { row ->
            VisualShelfRow(row, shown, arranging, onBookClick, onMove)
        }
    }
}

@Composable
private fun VisualShelfRow(row: List<Book>, allOnShelf: List<Book>, arranging: Boolean, onBookClick: (Book) -> Unit, onMove: (Book, Int) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
            .background(Wood)
            .padding(horizontal = 9.dp, vertical = 7.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(ShelfInterior)
                .padding(horizontal = 4.dp)
                .height(158.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            row.forEach { book ->
                val position = allOnShelf.indexOfFirst { it.id == book.id }
                val showCover = position >= 0 && position % 7 == 3
                Column(
                    Modifier.width(if (showCover) 42.dp else 34.dp).clickable(onClick = { onBookClick(book) }),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val spineHeight = (105 + (book.title.hashCode().ushr(1) % 43)).dp
                    val spineColor = CoverColors[book.title.hashCode().ushr(1) % CoverColors.size]
                    if (showCover) {
                        BookCover(book, Modifier.width(40.dp).height(132.dp))
                    } else {
                        Box(
                            Modifier
                                .width((27 + (book.author.hashCode().ushr(1) % 8)).dp)
                                .height(spineHeight)
                                .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                                .background(spineColor)
                                .padding(horizontal = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                Modifier
                                    .align(Alignment.CenterStart)
                                    .fillMaxHeight()
                                    .width(2.dp)
                                    .background(Color.Black.copy(alpha = .14f))
                            )
                            Box(
                                Modifier
                                    .width(spineHeight - 18.dp)
                                    .height(24.dp)
                                    .graphicsLayer { rotationZ = -90f },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    book.title,
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    lineHeight = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                            Box(Modifier.align(Alignment.TopCenter).padding(top = 7.dp).width(20.dp).height(1.dp).background(Color.White.copy(alpha = .56f)))
                            Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 7.dp).width(20.dp).height(1.dp).background(Color.White.copy(alpha = .56f)))
                        }
                    }
                    if (arranging) {
                        Row(Modifier.height(32.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onMove(book, -1) }, enabled = position > 0, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.ChevronLeft, "Move earlier", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onMove(book, 1) }, enabled = position >= 0 && position < allOnShelf.lastIndex, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.ChevronRight, "Move later", modifier = Modifier.size(18.dp))
                            }
                        }
                    } else {
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
            Spacer(Modifier.weight(1f))
        }
        Box(Modifier.fillMaxWidth().height(12.dp).background(WoodLight, RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)))
        Box(Modifier.fillMaxWidth().height(5.dp).padding(horizontal = 3.dp).background(WoodShadow, RoundedCornerShape(bottomStart = 2.dp, bottomEnd = 2.dp)))
    }
}

@Composable
private fun BookcaseHeader(shelfName: String, shelfCount: Int, totalCount: Int) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
            .background(Wood)
            .padding(8.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 5.dp, bottomEnd = 5.dp))
                .background(WoodLight)
                .padding(horizontal = 15.dp, vertical = 17.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("✦  BETWEEN THE PAGES  ✦", color = Color(0xFFFFF1D6), fontSize = 10.sp, letterSpacing = 1.7.sp, fontWeight = FontWeight.Bold)
                Text(shelfName, color = Color(0xFFFFF8E9), fontSize = 27.sp, lineHeight = 31.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 5.dp))
                Text("$shelfCount on this shelf  ·  $totalCount in your library", color = Color(0xFFFFE6C6), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
        Box(Modifier.fillMaxWidth().height(5.dp).background(WoodShadow, RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp)))
    }
}

@Composable
private fun ReadingCalendar(books: List<Book>) {
    var month by remember { mutableStateOf(YearMonth.now()) }
    val finished = books.filter { it.finishedOn.isNotBlank() }.groupBy { it.finishedOn }
    val firstDay = month.atDay(1).dayOfWeek.value % 7
    val totalCells = ((firstDay + month.lengthOfMonth() + 6) / 7) * 7
    LazyColumn(contentPadding = PaddingValues(start = 22.dp, top = 28.dp, end = 22.dp, bottom = 100.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { PageHeader("Little milestones", "Reading calendar") }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF7)), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { month = month.minusMonths(1) }) { Icon(Icons.Default.ChevronLeft, "Previous month") }
                        Text("${month.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${month.year}", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        IconButton(onClick = { month = month.plusMonths(1) }) { Icon(Icons.Default.ChevronRight, "Next month") }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        listOf("S", "M", "T", "W", "T", "F", "S").forEach { Text(it, color = Muted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp)) }
                    }
                    for (week in 0 until totalCells / 7) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            for (dayIndex in 0..6) {
                                val day = week * 7 + dayIndex - firstDay + 1
                                Box(Modifier.weight(1f).aspectRatio(1f).padding(3.dp).clip(CircleShape).background(if (day in 1..month.lengthOfMonth() && finished.containsKey(month.atDay(day).toString())) Color(0xFFE4EADD) else Color.Transparent), contentAlignment = Alignment.Center) {
                                    if (day in 1..month.lengthOfMonth()) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(day.toString(), fontSize = 12.sp, color = Ink)
                                            if (finished.containsKey(month.atDay(day).toString())) Box(Modifier.padding(top = 2.dp).size(4.dp).background(Sage, CircleShape))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Text("FINISHED THIS MONTH", fontSize = 11.sp, letterSpacing = 1.3.sp, color = Muted, fontWeight = FontWeight.SemiBold)
            val monthBooks = books.filter { it.finishedOn.startsWith(month.toString()) }.sortedByDescending { it.finishedOn }
            if (monthBooks.isEmpty()) Text("No finished covers yet this month. Every page counts.", color = Muted, fontSize = 14.sp, modifier = Modifier.padding(top = 10.dp))
            monthBooks.forEach { book ->
                Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    BookCover(book, Modifier.width(48.dp).height(66.dp))
                    Column(Modifier.padding(start = 12.dp)) { Text(book.title, fontWeight = FontWeight.SemiBold); Text(book.finishedOn, color = Muted, fontSize = 12.sp) }
                }
            }
        }
    }
}

@Composable
private fun StyleScreen(books: List<Book>, wall: Int, onWall: (Int) -> Unit, light: Boolean, onLight: (Boolean) -> Unit, decor: Int, onDecor: (Int) -> Unit, reminder: Boolean, onReminder: (Boolean) -> Unit) {
    val walls = listOf("Linen", "Sage", "Clay", "Dusk")
    val wallColors = listOf(Color(0xFFEDE7DB), Color(0xFFDDE5D8), Color(0xFFEAD9CD), Color(0xFFDCDCE8))
    val decors = listOf("Plants", "Art prints", "Minimal")
    LazyColumn(contentPadding = PaddingValues(start = 22.dp, top = 28.dp, end = 22.dp, bottom = 100.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { PageHeader("Make it yours", "My reading nook") }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = wallColors[wall]), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().height(250.dp)) {
                Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (light) Text("✦     ·        ✦", color = Terracotta, fontSize = 17.sp)
                    Text("${walls[wall]} walls · ${decors[decor]}", color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
                    Row(Modifier.fillMaxWidth().height(112.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.Bottom) {
                        if (decors[decor] == "Plants") Text("❧", color = Sage, fontSize = 30.sp, modifier = Modifier.padding(end = 8.dp, bottom = 3.dp))
                        books.take(5).forEach { book ->
                            BookCover(book, Modifier.width(56.dp).height(92.dp).padding(horizontal = 3.dp))
                        }
                        if (decors[decor] == "Art prints") Text("▧", color = Terracotta, fontSize = 30.sp, modifier = Modifier.padding(start = 8.dp, bottom = 26.dp))
                    }
                    Box(Modifier.fillMaxWidth().height(14.dp).background(Color(0xFF927050), RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)))
                    Box(Modifier.fillMaxWidth().height(5.dp).padding(horizontal = 4.dp).background(Color(0xFF73543B), RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp)))
                }
            }
        }
        item {
            SettingsGroup("WALL COLOR", walls, wall, onWall, wallColors)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF7)), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Terracotta)
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) { Text("Fairy lights", fontWeight = FontWeight.SemiBold); Text("A little glow for your nook", color = Muted, fontSize = 12.sp) }
                    Switch(light, onLight)
                }
            }
        }
        item { SettingsGroup("SHELF DECOR", decors, decor, onDecor) }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF2E7DC)), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.NotificationsActive, null, tint = Terracotta)
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) { Text("Daily reading reminder", fontWeight = FontWeight.SemiBold); Text("Every day at 8:00 pm", color = Muted, fontSize = 12.sp) }
                    Switch(reminder, onReminder)
                }
            }
        }
        item { Text("Your choices are saved on this device.", color = Muted, fontSize = 12.sp) }
    }
}

@Composable
private fun SettingsGroup(title: String, options: List<String>, selected: Int, onSelect: (Int) -> Unit, swatches: List<Color>? = null) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF7)), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Muted, fontSize = 10.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEachIndexed { index, option ->
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { onSelect(index) }.background(if (index == selected) Color(0xFFF2E7DC) else Color(0xFFF7F3ED)).padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (swatches != null) Box(Modifier.fillMaxWidth().height(26.dp).clip(RoundedCornerShape(7.dp)).background(swatches[index]))
                        else Text(when (option) { "Plants" -> "❧"; "Art prints" -> "▧"; else -> "···" }, fontSize = 20.sp, color = Terracotta)
                        Text(option, fontSize = 10.sp, maxLines = 1, modifier = Modifier.padding(top = 5.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun FriendsScreen(store: BookStore) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val inviteCode = remember { store.string("invite_code", "").ifBlank { "PAGE-${UUID.randomUUID().toString().take(4).uppercase()}".also { store.putString("invite_code", it) } } }
    LazyColumn(contentPadding = PaddingValues(start = 22.dp, top = 28.dp, end = 22.dp, bottom = 100.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { PageHeader("Stories are better shared", "Reading friends") }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE9E5D9)), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(20.dp)) {
                    Icon(Icons.Default.PersonAddAlt1, null, tint = Terracotta, modifier = Modifier.size(28.dp))
                    Text("Invite a reading friend", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp))
                    Text("Share your invite code to connect. Your personal library stays private until you choose to share.", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp))
                    Surface(Modifier.fillMaxWidth().padding(top = 16.dp), shape = RoundedCornerShape(12.dp), color = Color(0xFFFFFCF7)) {
                        Text(inviteCode, Modifier.padding(14.dp), fontSize = 19.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold, color = Ink)
                    }
                    Button(onClick = {
                        val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, "Join my reading nook on Between the Pages with code $inviteCode") }
                        context.startActivity(Intent.createChooser(send, "Invite a friend"))
                    }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) { Icon(Icons.Default.PersonAddAlt1, null); Text("  Share invite") }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF7)), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Icon(Icons.Default.Groups, null, tint = Sage)
                    Text("Your circle will feel right at home", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp))
                    Text("Friend shelves, finished-book updates, and ratings need an optional sync service. For now, this app keeps your books on this phone and lets you share an invite message.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 5.dp))
                }
            }
        }
        item { Text("No account required. Nothing is uploaded.", color = Muted, fontSize = 12.sp) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookDialog(initial: Book?, onDismiss: () -> Unit, onSave: (Book) -> Unit, onDelete: (Book) -> Unit) {
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var author by remember(initial) { mutableStateOf(initial?.author.orEmpty()) }
    var shelf by remember(initial) { mutableStateOf(initial?.shelf ?: Shelf.TO_READ) }
    var progress by remember(initial) { mutableIntStateOf(initial?.progress ?: 0) }
    var rating by remember(initial) { mutableIntStateOf(initial?.rating ?: 0) }
    var isbn by remember(initial) { mutableStateOf(initial?.isbn.orEmpty()) }
    var coverUrl by remember(initial) { mutableStateOf(initial?.coverUrl.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add a book" else "Book details", fontWeight = FontWeight.SemiBold) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.height(440.dp)) {
                item { OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(author, { author = it }, label = { Text("Author") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(isbn, { isbn = it }, label = { Text("ISBN (best for real cover)") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(coverUrl, { coverUrl = it }, label = { Text("Cover image URL (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { Text("SHELF", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold) }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Shelf.entries.forEach { option -> FilterChip(selected = shelf == option, onClick = { shelf = option; if (option == Shelf.READ) progress = 100; if (option == Shelf.READING && progress == 100) progress = 1 }, label = { Text(option.label) }) }
                    }
                }
                if (shelf == Shelf.READING) item {
                    Column {
                        Text("Progress · $progress%", fontWeight = FontWeight.Medium)
                        Slider(value = progress.toFloat(), onValueChange = { progress = it.toInt() }, valueRange = 0f..99f)
                    }
                }
                if (shelf == Shelf.READ) item {
                    Column {
                        Text("Your rating", fontWeight = FontWeight.Medium)
                        Row { (1..5).forEach { star -> IconButton(onClick = { rating = star }) { Icon(Icons.Default.Star, "Rate $star stars", tint = if (star <= rating) Terracotta else Color(0xFFD9CDBE)) } } }
                    }
                }
                if (initial != null) item { Text("Saved on this device", color = Muted, fontSize = 12.sp) }
            }
        },
        confirmButton = { TextButton(onClick = {
            if (title.isNotBlank()) {
                val finished = if (shelf == Shelf.READ) initial?.finishedOn?.takeIf { it.isNotBlank() } ?: LocalDate.now().toString() else ""
                onSave(Book(
                    initial?.id ?: UUID.randomUUID().toString(),
                    title.trim(),
                    author.trim().ifBlank { "Unknown author" },
                    shelf,
                    if (shelf == Shelf.READ) 100 else progress,
                    finished,
                    rating,
                    isbn.trim(),
                    coverUrl.trim()
                ))
            }
        }, enabled = title.isNotBlank()) { Text("Save") } },
        dismissButton = {
            Row {
                if (initial != null) TextButton(onClick = { onDelete(initial) }) { Text("Delete", color = Terracotta) }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

private fun shelfColor(shelf: Shelf): Color = when (shelf) {
    Shelf.TO_READ -> Color(0xFF788C72)
    Shelf.READING -> Color(0xFFB86F50)
    Shelf.READ -> Color(0xFF7B7894)
    Shelf.WISHLIST -> Color(0xFF598197)
}

private fun Context.scheduleReminder() {
    val alarm = getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = PendingIntent.getBroadcast(this, 2026, Intent(this, ReadingReminderReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    val next = java.util.Calendar.getInstance().apply {
        set(java.util.Calendar.HOUR_OF_DAY, 20); set(java.util.Calendar.MINUTE, 0); set(java.util.Calendar.SECOND, 0)
        if (timeInMillis <= System.currentTimeMillis()) add(java.util.Calendar.DAY_OF_YEAR, 1)
    }
    alarm.setInexactRepeating(AlarmManager.RTC_WAKEUP, next.timeInMillis, AlarmManager.INTERVAL_DAY, intent)
}

private fun Context.cancelReminder() {
    val intent = PendingIntent.getBroadcast(this, 2026, Intent(this, ReadingReminderReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    (getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(intent)
}

