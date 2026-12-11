package com.shixiaoshi0417.lunexsu.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
import com.shixiaoshi0417.lunexsu.data.model.Module
import com.shixiaoshi0417.lunexsu.data.model.ModuleUpdateInfo
import com.shixiaoshi0417.lunexsu.data.zygisk.BuiltinZygisk
import com.shixiaoshi0417.lunexsu.ksuApp
import com.shixiaoshi0417.lunexsu.ui.util.listModules
import com.shixiaoshi0417.lunexsu.ui.util.module.sanitizeVersionString
import com.shixiaoshi0417.lunexsu.ui.util.readJson
import okhttp3.CacheControl
import okhttp3.Request
import org.json.JSONArray

class ModuleRepositoryImpl : ModuleRepository {

    companion object {
        private const val TAG = "ModuleRepository"
    }

    override suspend fun getModules(): Result<List<Module>> = withContext(Dispatchers.IO) {
        runCatching {
            val result = listModules(requireSuccess = true)
            val array = JSONArray(result)
            // The built-in Zygisk backends are managed from Settings, where every change needs a reboot.
            val builtin = BuiltinZygisk.ownedModuleIds()
            (0 until array.length())
                .asSequence()
                .map { array.getJSONObject(it) }
                .filter { it.getString("id") !in builtin }
                .map { obj ->
                    Module(
                        id = obj.getString("id"),
                        name = obj.optString("name"),
                        author = obj.optString("author", "Unknown"),
                        version = obj.optString("version", "Unknown"),
                        versionCode = obj.optInt("versionCode", 0),
                        description = obj.optString("description"),
                        enabled = obj.getBoolean("enabled"),
                        update = obj.optBoolean("update"),
                        remove = obj.getBoolean("remove"),
                        updateJson = obj.optString("updateJson"),
                        hasWebUi = obj.optBoolean("web"),
                        hasActionScript = obj.optBoolean("action"),
                        metamodule = (obj.optInt("metamodule") != 0) || obj.optBoolean("metamodule"),
                        actionIconPath = obj.optString("actionIcon").takeIf { it.isNotBlank() },
                        webUiIconPath = obj.optString("webuiIcon").takeIf { it.isNotBlank() },
                        preinit = obj.optString("preinit")
                    )
                }.toList()
        }
    }

    override suspend fun checkUpdate(module: Module): Result<ModuleUpdateInfo> = runCatching {
        if (module.updateJson.isEmpty() || module.remove || module.update || !module.enabled) {
            return@runCatching ModuleUpdateInfo.Empty
        }

        val request = Request.Builder().url(module.updateJson)
            .cacheControl(CacheControl.Builder().noCache().build())
            .build()
        val updateJson = ksuApp.updateHttpClient.newCall(request).readJson(timeoutMillis = 5_000)
        var version = updateJson.optString("version", "")
        version = sanitizeVersionString(version)
        val versionCode = updateJson.optInt("versionCode", 0)
        val zipUrl = updateJson.optString("zipUrl", "")
        val changelog = updateJson.optString("changelog", "")

        if (versionCode <= module.versionCode || zipUrl.isEmpty()) {
            ModuleUpdateInfo.Empty
        } else {
            ModuleUpdateInfo(zipUrl, version, changelog, versionCode)
        }
    }
}
