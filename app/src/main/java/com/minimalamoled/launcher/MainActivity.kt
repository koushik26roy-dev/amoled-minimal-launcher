package com.minimalamoled.launcher

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.Collator
import java.util.Locale

private data class LaunchableApp(val label: String, val packageName: String)

class MainActivity : ComponentActivity() {
    private val apps = mutableStateListOf<LaunchableApp>()
    private var searchQuery by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.BLACK
        loadApps()
        setContent {
            MaterialTheme {
                LauncherScreen(
                    apps = apps,
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onLaunch = ::launchApp
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadApps()
    }

    @Suppress("DEPRECATION")
    private fun loadApps() {
        lifecycleScope.launch {
            val installed = withContext(Dispatchers.IO) {
                val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    packageManager.queryIntentActivities(
                        intent,
                        PackageManager.ResolveInfoFlags.of(0)
                    )
                } else {
                    packageManager.queryIntentActivities(intent, 0)
                }
                val collator = Collator.getInstance(Locale.getDefault())
                resolveInfos
                    .asSequence()
                    .filter { it.activityInfo.packageName != packageName }
                    .map {
                        LaunchableApp(
                            label = it.loadLabel(packageManager).toString(),
                            packageName = it.activityInfo.packageName
                        )
                    }
                    .distinctBy { it.packageName }
                    .sortedWith { first, second -> collator.compare(first.label, second.label) }
                    .toList()
            }
            apps.clear()
            apps.addAll(installed)
        }
    }

    private fun launchApp(app: LaunchableApp) {
        packageManager.getLaunchIntentForPackage(app.packageName)?.let { launchIntent ->
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { startActivity(launchIntent) }
        }
    }
}

@Composable
private fun LauncherScreen(
    apps: List<LaunchableApp>,
    query: String,
    onQueryChange: (String) -> Unit,
    onLaunch: (LaunchableApp) -> Unit
) {
    val filteredApps = apps.filter { it.label.contains(query.trim(), ignoreCase = true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 28.dp)
            .padding(top = 30.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "MINIMAL AMOLED",
            color = Color(0xFF777777),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 2.2.sp
        )
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 25.dp, bottom = 22.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            textStyle = TextStyle(
                color = Color(0xFFF2F2F2),
                fontSize = 16.sp
            ),
            decorationBox = { innerTextField ->
                Box {
                    if (query.isEmpty()) {
                        Text("Search apps", color = Color(0xFF666666), fontSize = 16.sp)
                    }
                    innerTextField()
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            items(filteredApps, key = { it.packageName }) { app ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLaunch(app) }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = app.label,
                        color = Color(0xFFE6E6E6),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }
            if (filteredApps.isEmpty()) {
                item {
                    Text(
                        text = if (apps.isEmpty()) "No launchable apps found" else "No matching apps",
                        color = Color(0xFF777777),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 18.dp)
                    )
                }
            }
        }
    }
}
