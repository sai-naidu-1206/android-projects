package com.example.fragmentlogin

import android.app.*
import android.content.*
import android.media.*
import android.net.Uri
import android.os.*
import android.provider.*
import android.util.Log
import android.view.*
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.*
import androidx.fragment.app.Fragment
import androidx.work.*

val AppPurple = Color(0xFF6200EE)

@Composable
fun StandardButton(text: String, onClick: () -> Unit) {
    Button(onClick, Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(4.dp), colors = ButtonDefaults.buttonColors(AppPurple)) {
        Text(text.uppercase(), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

class LoginFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?) = ComposeView(requireContext()).apply {
        setContent {
            var u by remember { mutableStateOf("") }; var p by remember { mutableStateOf("") }
            Column(Modifier.fillMaxSize().padding(24.dp), Arrangement.Center) {
                Text("Username", color = Color.Gray); TextField(u, { u = it }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(16.dp)); Text("Password", color = Color.Gray); TextField(p, { p = it }, Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation())
                Spacer(Modifier.height(32.dp)); Box(Modifier.fillMaxWidth(), Alignment.Center) { Button({ if (u == "sai" && p == "123") { parentFragmentManager.beginTransaction().replace(R.id.fragment_container, SuccessFragment()).commit() } else Toast.makeText(context, "Login Failed", Toast.LENGTH_SHORT).show() }, shape = RoundedCornerShape(4.dp), colors = ButtonDefaults.buttonColors(AppPurple)) { Text("LOGIN") } }
            }
        }
    }
}

class SuccessFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?) = ComposeView(requireContext()).apply {
        setContent {
            Column(Modifier.fillMaxSize().background(Color.White).padding(24.dp), Arrangement.Center, Alignment.CenterHorizontally) {
                Text("sai Login Success", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AppPurple)
                Spacer(Modifier.height(32.dp))
                Button({ (activity as? MainActivity)?.setLoggedIn(true) }, shape = RoundedCornerShape(4.dp), colors = ButtonDefaults.buttonColors(AppPurple)) { Text("OK") }
            }
        }
    }
}

class DashboardFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?) = ComposeView(requireContext()).apply {
        setContent {
            val ctx = LocalContext.current; var batt by remember { mutableStateOf("0%") }; var chg by remember { mutableStateOf(false) }
            var showB by remember { mutableStateOf(false) }; var showP by remember { mutableStateOf(false) }
            DisposableEffect(Unit) {
                val r = object : BroadcastReceiver() { override fun onReceive(c: Context?, i: Intent?) { batt = "${i?.getIntExtra("level", -1)}%"; val st = i?.getIntExtra("status", -1); chg = st == 2 || st == 5 } }
                ctx.registerReceiver(r, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                onDispose { ctx.unregisterReceiver(r) }
            }
            if (showB) BatteryInfoDialog { showB = false }
            if (showP) MediaPlayerDialog({ ctx.stopService(Intent(ctx, MusicService::class.java)); showP = false }, { showP = false })
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
                Text("Battery Level: $batt", color = Color.Gray, fontSize = 12.sp); Text("Charging: $chg", color = Color.Gray, fontSize = 12.sp); Spacer(Modifier.height(16.dp))
                StandardButton("Battery Info") { showB = true }; Spacer(Modifier.height(8.dp))
                StandardButton("Start Background Worker") {}; Spacer(Modifier.height(8.dp))
                StandardButton("PDF Downloader (Periodic)") { WorkManager.getInstance(ctx).enqueue(OneTimeWorkRequestBuilder<DownloadWorker>().build()); Toast.makeText(ctx, "Download Started", Toast.LENGTH_SHORT).show() }; Spacer(Modifier.height(8.dp))
                StandardButton("Start Player") { ctx.startService(Intent(ctx, MusicService::class.java)); showP = true }; Spacer(Modifier.height(8.dp))
                StandardButton("Stop Player") { ctx.stopService(Intent(ctx, MusicService::class.java)) }; Spacer(Modifier.height(8.dp))
                StandardButton("View Contacts") { ctx.startActivity(Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)) }; Spacer(Modifier.height(8.dp))
                StandardButton("Open Browser") { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))) }; Spacer(Modifier.height(8.dp))
                StandardButton("Open Dialer") { ctx.startActivity(Intent(Intent.ACTION_DIAL)) }; Spacer(Modifier.height(8.dp))
                StandardButton("Camera") { ctx.startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE)) }; Spacer(Modifier.height(8.dp))
                StandardButton("Start Service") { ctx.startService(Intent(ctx, CounterService::class.java)) }; Spacer(Modifier.height(8.dp))
                StandardButton("Stop Service") { ctx.stopService(Intent(ctx, CounterService::class.java)) }; Spacer(Modifier.height(8.dp))
                StandardButton("Go to Fragment Lab") { (activity as? MainActivity)?.supportFragmentManager?.beginTransaction()?.replace(R.id.fragment_container, LabFragment())?.addToBackStack(null)?.commit() }
            }
        }
    }
}

@Composable
fun BatteryInfoDialog(onClose: () -> Unit) {
    val i = LocalContext.current.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    androidx.compose.material3.AlertDialog(onDismissRequest = onClose, title = { Text("Battery Information", fontWeight = FontWeight.Bold) }, text = { Column { Text("Level: ${i?.getIntExtra("level", -1)}%"); Text("Health: Good"); Text("Voltage: ${i?.getIntExtra("voltage", -1)}mV"); Text("Temperature: ${i?.getIntExtra("temperature", -1)?.div(10.0)}°C") } }, confirmButton = { TextButton(onClick = onClose) { Text("CLOSE", color = AppPurple) } })
}

@Composable
fun MediaPlayerDialog(onStop: () -> Unit, onMin: () -> Unit) {
    androidx.compose.material3.AlertDialog(onDismissRequest = onMin, title = { Text("Small Media Player", fontWeight = FontWeight.Bold) }, text = { Text("🎵 Playing: Default Ringtone") }, confirmButton = { Row { TextButton(onStop) { Text("STOP MUSIC", color = AppPurple) }; TextButton(onMin) { Text("MINIMIZE", color = AppPurple) } } })
}

class LabFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?) = ComposeView(requireContext()).apply {
        setContent {
            val opts = listOf("1", "2", "3", "4", "5"); var exp by remember { mutableStateOf(false) }; var sel by remember { mutableStateOf(opts[4]) }
            Column(Modifier.fillMaxSize().padding(24.dp), Arrangement.Center, Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button({}, shape = RoundedCornerShape(4.dp), colors = ButtonDefaults.buttonColors(AppPurple)) { Text("ADD FRAGMENT") }
                    Spacer(Modifier.width(8.dp)); Row(Modifier.clickable { exp = true }.padding(8.dp)) { Text(sel, fontSize = 18.sp); Icon(Icons.Default.ArrowDropDown, null) }
                    DropdownMenu(exp, { exp = false }) { opts.forEach { o -> DropdownMenuItem(text = { Text(o) }, onClick = { sel = o; exp = false }) } }
                }
                Spacer(Modifier.height(32.dp)); Box(Modifier.size(200.dp).background(Color(0xFFE0E0E0)), Alignment.Center) { Text("Fragment $sel", color = Color.DarkGray, fontSize = 20.sp) }
                Spacer(Modifier.height(32.dp)); StandardButton("Back to Dashboard") { parentFragmentManager.popBackStack() }
            }
        }
    }
}

class CounterService : Service() {
    private val h = Handler(Looper.getMainLooper()); private var c = 0; private val r = object : Runnable { override fun run() { Log.d("CounterService", "Counter: ${++c}"); h.postDelayed(this, 1000) } }
    override fun onStartCommand(i: Intent?, f: Int, s: Int) = START_STICKY.also { h.removeCallbacks(r); h.post(r) }
    override fun onDestroy() = super.onDestroy().also { h.removeCallbacks(r) }
    override fun onBind(intent: Intent?) = null
}

class MusicService : Service() {
    private var r: Ringtone? = null
    override fun onStartCommand(i: Intent?, f: Int, s: Int): Int {
        if (r == null) {
            try {
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                r = RingtoneManager.getRingtone(this, uri).apply { 
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) isLooping = true
                    play() 
                }
                Toast.makeText(this, "Music Started", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) { Log.e("MusicService", "Error", e) }
        }
        return START_STICKY
    }
    override fun onDestroy() = super.onDestroy().also { r?.stop(); r = null; Toast.makeText(this, "Music Stopped", Toast.LENGTH_SHORT).show() }
    override fun onBind(intent: Intent?) = null
}

class DownloadWorker(c: Context, p: WorkerParameters) : Worker(c, p) {
    override fun doWork() = try {
        val dm = applicationContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        dm.enqueue(DownloadManager.Request(Uri.parse("https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf")).setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED).setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "sample.pdf"))
        Result.success()
    } catch (e: Exception) { Result.failure() }
}
