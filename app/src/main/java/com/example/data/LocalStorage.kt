package com.example.data

import android.content.Context
import com.example.model.AssetCategory
import com.example.model.AssetItem
import com.example.model.DebtItem
import com.example.model.DebtType
import com.example.model.DeceasedGender
import com.example.model.HeirsInput
import com.example.model.HuqooqAllah
import com.example.model.StandaloneDebtsData
import com.example.model.StandaloneWillData
import com.example.model.WillItem
import com.example.model.WirasatData
import org.json.JSONArray
import org.json.JSONObject

/**
 * مکمل طور پر آف لائن لوکل اسٹوریج (SharedPreferences + org.json)۔
 * تینوں ماڈیولز (قرض، وصیت، میراث) بالکل الگ الگ کلیدوں میں محفوظ ہوتے ہیں
 * تاکہ ایک ونڈو کی تبدیلی دوسری ونڈو پر کوئی اثر نہ ڈالے۔
 */
class LocalStorage(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // --- 1. مستقل قرض کھاتہ ---
    fun loadStandaloneDebts(): StandaloneDebtsData {
        val raw = prefs.getString(KEY_STANDALONE_DEBTS, null) ?: return StandaloneDebtsData()
        return try {
            val obj = JSONObject(raw)
            StandaloneDebtsData(debts = decodeDebtsArray(obj.optJSONArray("debts")))
        } catch (_: Exception) {
            StandaloneDebtsData()
        }
    }

    fun saveStandaloneDebts(data: StandaloneDebtsData) {
        val obj = JSONObject().apply {
            put("debts", encodeDebtsArray(data.debts))
        }
        prefs.edit().putString(KEY_STANDALONE_DEBTS, obj.toString()).apply()
    }

    fun clearStandaloneDebts() {
        prefs.edit().remove(KEY_STANDALONE_DEBTS).apply()
    }

    // --- 2. مستقل وصیت ماڈیول ---
    fun loadStandaloneWill(): StandaloneWillData {
        val raw = prefs.getString(KEY_STANDALONE_WILL, null) ?: return StandaloneWillData()
        return try {
            val obj = JSONObject(raw)
            StandaloneWillData(
                referenceEstatePkr = obj.optDouble("referenceEstatePkr", 0.0),
                wills = decodeWillsArray(obj.optJSONArray("wills")),
                generalNote = obj.optString("generalNote", "")
            )
        } catch (_: Exception) {
            StandaloneWillData()
        }
    }

    fun saveStandaloneWill(data: StandaloneWillData) {
        val obj = JSONObject().apply {
            put("referenceEstatePkr", data.referenceEstatePkr)
            put("wills", encodeWillsArray(data.wills))
            put("generalNote", data.generalNote)
        }
        prefs.edit().putString(KEY_STANDALONE_WILL, obj.toString()).apply()
    }

    fun clearStandaloneWill() {
        prefs.edit().remove(KEY_STANDALONE_WILL).apply()
    }

    // --- 3. مستقل میراث / وراثت تقسیم ماڈیول ---
    fun load(): WirasatData {
        val raw = prefs.getString(KEY_MIRATH_DATA, null) ?: return WirasatData()
        return try {
            decodeMirath(JSONObject(raw))
        } catch (_: Exception) {
            WirasatData()
        }
    }

    fun save(data: WirasatData) {
        val json = encodeMirath(data).toString()
        prefs.edit().putString(KEY_MIRATH_DATA, json).apply()
    }

    fun clearAll() {
        prefs.edit().remove(KEY_MIRATH_DATA).apply()
    }

    // --- Shared JSON helpers ---
    private fun encodeDebtsArray(list: List<DebtItem>): JSONArray {
        val arr = JSONArray()
        list.forEach { debt ->
            arr.put(
                JSONObject().apply {
                    put("id", debt.id)
                    put("type", debt.type.name)
                    put("personName", debt.personName)
                    put("phoneNumber", debt.phoneNumber)
                    put("amountPkr", debt.amountPkr)
                    put("note", debt.note)
                }
            )
        }
        return arr
    }

    private fun decodeDebtsArray(arr: JSONArray?): List<DebtItem> {
        val out = mutableListOf<DebtItem>()
        arr ?: return out
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val typeName = obj.optString("type", DebtType.PAYABLE.name)
            val type = DebtType.entries.firstOrNull { it.name == typeName } ?: DebtType.PAYABLE
            out.add(
                DebtItem(
                    id = obj.optString("id"),
                    type = type,
                    personName = obj.optString("personName", ""),
                    phoneNumber = obj.optString("phoneNumber", ""),
                    amountPkr = obj.optDouble("amountPkr", 0.0),
                    note = obj.optString("note", "")
                )
            )
        }
        return out
    }

    private fun encodeWillsArray(list: List<WillItem>): JSONArray {
        val arr = JSONArray()
        list.forEach { will ->
            arr.put(
                JSONObject().apply {
                    put("id", will.id)
                    put("purposeOrName", will.purposeOrName)
                    put("amountPkr", will.amountPkr)
                    put("note", will.note)
                }
            )
        }
        return arr
    }

    private fun decodeWillsArray(arr: JSONArray?): List<WillItem> {
        val out = mutableListOf<WillItem>()
        arr ?: return out
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            out.add(
                WillItem(
                    id = obj.optString("id"),
                    purposeOrName = obj.optString("purposeOrName", ""),
                    amountPkr = obj.optDouble("amountPkr", 0.0),
                    note = obj.optString("note", "")
                )
            )
        }
        return out
    }

    private fun encodeMirath(data: WirasatData): JSONObject {
        val root = JSONObject()
        root.put("testatorName", data.testatorName)
        root.put("burialExpensesPkr", data.burialExpensesPkr)

        val assetsArray = JSONArray()
        data.assets.forEach { asset ->
            assetsArray.put(
                JSONObject().apply {
                    put("id", asset.id)
                    put("category", asset.category.name)
                    put("description", asset.description)
                    put("valuePkr", asset.valuePkr)
                    put("isAmanat", asset.isAmanat)
                }
            )
        }
        root.put("assets", assetsArray)
        root.put("debts", encodeDebtsArray(data.debts))
        root.put(
            "huqooqAllah",
            JSONObject().apply {
                put("amountPkr", data.huqooqAllah.amountPkr)
                put("note", data.huqooqAllah.note)
            }
        )
        root.put("wills", encodeWillsArray(data.wills))

        val h = data.heirsInput
        root.put(
            "heirsInput",
            JSONObject().apply {
                put("gender", h.gender.name)
                put("wives", h.wives)
                put("husband", h.husband)
                put("father", h.father)
                put("mother", h.mother)
                put("sons", h.sons)
                put("daughters", h.daughters)
                put("grandfather", h.grandfather)
                put("grandmother", h.grandmother)
                put("brothers", h.brothers)
                put("sisters", h.sisters)
            }
        )
        return root
    }

    private fun decodeMirath(root: JSONObject): WirasatData {
        val assets = mutableListOf<AssetItem>()
        root.optJSONArray("assets")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val catName = obj.optString("category", AssetCategory.CASH.name)
                val cat = AssetCategory.entries.firstOrNull { it.name == catName }
                    ?: AssetCategory.OTHER
                assets.add(
                    AssetItem(
                        id = obj.optString("id"),
                        category = cat,
                        description = obj.optString("description", ""),
                        valuePkr = obj.optDouble("valuePkr", 0.0),
                        isAmanat = obj.optBoolean("isAmanat", false)
                    )
                )
            }
        }

        val huqooqObj = root.optJSONObject("huqooqAllah")
        val huqooqAllah = if (huqooqObj != null) {
            HuqooqAllah(
                amountPkr = huqooqObj.optDouble("amountPkr", 0.0),
                note = huqooqObj.optString("note", "")
            )
        } else {
            HuqooqAllah()
        }

        val heirsObj = root.optJSONObject("heirsInput")
        val heirsInput = if (heirsObj != null) {
            val genderName = heirsObj.optString("gender", DeceasedGender.MALE.name)
            val gender = DeceasedGender.entries.firstOrNull { it.name == genderName }
                ?: DeceasedGender.MALE
            HeirsInput(
                gender = gender,
                wives = heirsObj.optInt("wives", 0).coerceIn(0, 4),
                husband = heirsObj.optInt("husband", 0).coerceIn(0, 1),
                father = heirsObj.optInt("father", 0).coerceIn(0, 1),
                mother = heirsObj.optInt("mother", 0).coerceIn(0, 1),
                sons = heirsObj.optInt("sons", 0).coerceAtLeast(0),
                daughters = heirsObj.optInt("daughters", 0).coerceAtLeast(0),
                grandfather = heirsObj.optInt("grandfather", 0).coerceIn(0, 1),
                grandmother = heirsObj.optInt("grandmother", 0).coerceIn(0, 1),
                brothers = heirsObj.optInt("brothers", 0).coerceAtLeast(0),
                sisters = heirsObj.optInt("sisters", 0).coerceAtLeast(0)
            )
        } else {
            HeirsInput()
        }

        return WirasatData(
            testatorName = root.optString("testatorName", ""),
            assets = assets,
            burialExpensesPkr = root.optDouble("burialExpensesPkr", 0.0),
            debts = decodeDebtsArray(root.optJSONArray("debts")),
            huqooqAllah = huqooqAllah,
            wills = decodeWillsArray(root.optJSONArray("wills")),
            heirsInput = heirsInput
        )
    }

    companion object {
        private const val PREFS_NAME = "wasiyyat_wirasat_prefs"
        private const val KEY_STANDALONE_DEBTS = "standalone_debts_json_v1"
        private const val KEY_STANDALONE_WILL = "standalone_will_json_v1"
        private const val KEY_MIRATH_DATA = "wirasat_data_json_v1"
    }
}
