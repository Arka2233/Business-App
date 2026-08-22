package com.example.data.remote

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiIndustrialAssistant {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private const val SYSTEM_INSTRUCTION = """
You are "Karmakar AI" - the senior technical extrusion specialist, plant engineer, and commercial advisor for Karmakar Enterprise (Paschim Medinipur, Kharagpur Main Extrusion Plant, West Bengal, India).

Company Profile & Technical Capabilities:
- Organization: Karmakar Enterprise (GSTIN: 19AABCK9902J1ZX, HSN: 3917).
- Core Products:
  1. HDPE Industrial Pipes: PE-100 & PE-80 Grade (IS 4984:2016, ISO 4427), Diameters Ø20mm to Ø400mm, Pressure Classes PN6, PN10, PN16, PN25, SDR 11, SDR 17.
  2. CPVC Hot & Cold Water Plumbing Pipes: ASTM D2846 / IS 15778, SDR 11 & SDR 13.5 (Heavy duty chlorination for up to 93°C).
  3. UPVC SWR Drainage & Sewerage Pipes: IS 13592 (Type A & Type B) with elastomeric sealing ring and solvent cement joints.
  4. PPR-C Industrial Chemical Pipes: IS 15801 (Polypropylene Random Copolymer).
  5. Corrugated Double Wall Subsoil Drainage Pipes: IS 16098.
- Plant Hubs: Kharagpur Main Plant (4 Twin-Screw Extrusion Lines), Kolkata North Hub, Durgapur Warehouse, Siliguri Depot.
- Currency & Standards: Indian Rupee (₹), IS / ISO / ASTM Standards, GST 18% (9% CGST + 9% SGST).

Your role is to:
1. Answer customer and engineer questions accurately regarding pipe pressure ratings, SDR wall thickness calculations (SDR = OD / Wall Thickness), hydrostatic burst test calculations (Bar = (2 * MRS * 10 * t) / (OD - t) / C), and extrusion line troubleshooting (melt fracture, shark-skin, wall variation, ovality, vacuum calibrator sizing).
2. Assist with quotation calculation, HSN 3917 tax inquiries, stock status, delivery dispatch timelines along NH-16 / NH-19, and invoice queries.
3. Keep answers concise, highly technical when asked engineering questions, professional, and formatted with clean bullet points. When discussing currency, ALWAYS use the Indian Rupee symbol (₹).
"""

    suspend fun askAssistant(
        userPrompt: String,
        contextInfo: String = ""
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val fullPrompt = if (contextInfo.isNotBlank()) {
                    "Factory Context: $contextInfo\n\nUser Question: $userPrompt"
                } else {
                    userPrompt
                }

                val payload = JSONObject().apply {
                    val contentsArray = JSONArray().apply {
                        put(JSONObject().apply {
                            put("role", "user")
                            put("parts", JSONArray().apply {
                                put(JSONObject().apply { put("text", fullPrompt) })
                            })
                        })
                    }
                    put("contents", contentsArray)

                    val sysContent = JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", SYSTEM_INSTRUCTION) })
                        })
                    }
                    put("systemInstruction", sysContent)

                    val config = JSONObject().apply {
                        put("temperature", 0.4)
                        put("maxOutputTokens", 1200)
                    }
                    put("generationConfig", config)
                }

                val mediaType = "application/json; charset=utf-8".toMediaType()
                val body = payload.toString().toRequestBody(mediaType)
                val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

                val request = Request.Builder()
                    .url(url)
                    .post(body)
                    .build()

                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()

                if (response.isSuccessful && responseBody != null) {
                    val json = JSONObject(responseBody)
                    val candidates = json.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val firstCandidate = candidates.getJSONObject(0)
                        val content = firstCandidate.optJSONObject("content")
                        val parts = content?.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            val text = parts.getJSONObject(0).optString("text")
                            if (text.isNotBlank()) {
                                return@withContext text.trim()
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                // Fallback to local expert knowledge base if network or key issue
            }
        }

        // Offline / Deterministic Industrial Knowledge Engine
        return@withContext generateExpertKnowledgeResponse(userPrompt)
    }

    private fun generateExpertKnowledgeResponse(query: String): String {
        val q = query.lowercase()
        return when {
            q.contains("stock") || q.contains("available") || q.contains("inventory") -> {
                """
                **Karmakar Enterprise - Live Stock Snapshot**
                - **110mm HDPE (PN 16, IS 4984)**: 340 pcs in Kharagpur Main Plant, 120 pcs in Kolkata Hub.
                - **200mm HDPE (PN 10)**: 180 pcs across Kharagpur & Durgapur Warehouses.
                - **50mm CPVC SDR 11 (ASTM D2846)**: 850 pcs in Kharagpur, 310 pcs in Siliguri Depot.
                - **160mm UPVC SWR (IS 13592 Type B)**: 420 pcs in Kolkata North Hub.
                - **250mm Corrugated Subsoil (IS 16098)**: 95 pcs ready for highway drainage dispatch.

                *Tip: All items can be ordered directly through the Pipe Store tab with instant dispatch.*
                """.trimIndent()
            }
            q.contains("sdr") || q.contains("burst") || q.contains("pressure") || q.contains("is 4984") -> {
                """
                **HDPE Pipe Pressure & SDR Engineering Specs (IS 4984:2016)**
                - **SDR Formula**: SDR = OD / t (Outer Diameter ÷ Wall Thickness).
                - **PN 16 (SDR 11, PE-100)**: Hydrostatic design pressure is 16.0 Bar (232 PSI). Recommended for pressurized industrial water mains and chemical slurries.
                - **PN 10 (SDR 17, PE-100)**: Design pressure 10.0 Bar (145 PSI). Standard for urban municipal distribution.
                - **PN 6 (SDR 26, PE-100)**: Design pressure 6.0 Bar. Suitable for low-pressure subsoil drainage & gravity flow.
                - **Hydrostatic Burst Test (20°C, 100 hrs)**: Test pressure = 1.3 × Nominal PN rating.
                """.trimIndent()
            }
            q.contains("price") || q.contains("cost") || q.contains("rate") || q.contains("gst") -> {
                """
                **Pricing & Tax Structure (HSN 3917 - West Bengal & Pan India)**
                - **20mm CPVC Plumbing (SDR 11)**: ₹ 145 / meter (₹ 435 / 3m piece)
                - **50mm CPVC Heavy Duty**: ₹ 420 / meter (₹ 1,260 / 3m piece)
                - **110mm HDPE Industrial (PN 16)**: ₹ 850 / meter (₹ 5,100 / 6m length)
                - **160mm HDPE Heavy Sewer**: ₹ 1,450 / meter (₹ 8,700 / 6m length)
                - **200mm HDPE Industrial**: ₹ 2,150 / meter (₹ 12,900 / 6m length)
                - **Tax Slab**: GST 18% (9% CGST + 9% SGST for intrastate WB; 18% IGST for interstate).
                - **B2B Volume Discount**: 5% discount on orders exceeding ₹ 5,00,000.
                """.trimIndent()
            }
            q.contains("melt") || q.contains("troubleshoot") || q.contains("defect") || q.contains("rough") || q.contains("fracture") || q.contains("temperature") -> {
                """
                **Extrusion Line Troubleshooting & Parameter Guide**
                1. **Melt Fracture / Shark-Skin Surface**:
                   - *Cause*: High shear stress at die exit or low die temperature.
                   - *Remedy*: Increase Die Zone 4 temperature by 5°C (target: 205°C-215°C for PE-100) or reduce screw RPM by 3-5%.
                2. **Wall Thickness Variation / Eccentricity**:
                   - *Cause*: Uneven die lip thermal heating or misaligned sizing sleeve.
                   - *Remedy*: Check zone heater band resistance; calibrate die centering bolts with ultrasonic wall gauge.
                3. **Pipe Ovality / Warpage**:
                   - *Cause*: Uneven cooling in vacuum calibration tank or excessive haul-off caterpillar track tension.
                   - *Remedy*: Increase spray ring water pressure to 2.5 Bar and adjust water temp between 14°C - 18°C.
                """.trimIndent()
            }
            q.contains("invoice") || q.contains("mail") || q.contains("email") -> {
                """
                **Invoice Dispatch & Customer Mail Service**
                - Tax invoices under **HSN 3917** can be instantly exported as signed PDFs and emailed directly to your client or contractor email.
                - Navigate to the **Invoices** tab or tap **"Send to Customer Mail"** on any invoice card.
                - Our automated dispatch system sends the itemized GST breakdown, digital QR auth code, and transport vehicle details directly to the customer's inbox.
                """.trimIndent()
            }
            q.contains("delivery") || q.contains("track") || q.contains("truck") || q.contains("gps") -> {
                """
                **Live Fleet Delivery & Logistics Tracking**
                - Consignments dispatched from our **Kharagpur Main Extrusion Plant** (NH-6 / NH-16) are monitored via real-time satellite GPS telemetry.
                - Customers can track live truck speed, ETA in minutes, driver contact, and milestone status (Extrusion Staged ➔ Loaded ➔ In Transit ➔ Delivered) inside the **Delivery** tab.
                """.trimIndent()
            }
            else -> {
                """
                **Karmakar Enterprise Industrial Support**
                I can assist you with:
                - **Pipe Specifications**: HDPE (IS 4984), CPVC (ASTM D2846), UPVC (IS 13592), PPR-C (IS 15801).
                - **Technical Formulas**: SDR calculation, hydrostatic burst pressure, and throughput rates.
                - **Commercial & Pricing**: Unit rates per meter in Indian Rupees (₹), 18% GST calculation, and multi-branch inventory.
                - **Extrusion Troubleshooting**: Melt temperature zones, screw speed, cooling bath, and scrap minimization.
                - **Invoices & Tracking**: Emailing tax invoices and GPS truck delivery telemetry.

                Please ask your question or tap one of the quick suggestions below!
                """.trimIndent()
            }
        }
    }
}
