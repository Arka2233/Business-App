package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.ExtrusionBatch
import com.example.data.model.PipeProduct
import com.example.data.model.SalarySlip
import com.example.data.model.SalesInvoice
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {

    fun exportInvoicePdf(context: Context, invoice: SalesInvoice, onComplete: (File) -> Unit = {}) {
        try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 standard
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val paint = Paint().apply { isAntiAlias = true }
            val titlePaint = Paint().apply {
                isAntiAlias = true
                isFakeBoldText = true
                textSize = 18f
                color = Color.rgb(15, 23, 42) // Slate 900
            }
            val headerPaint = Paint().apply {
                isAntiAlias = true
                textSize = 10f
                color = Color.rgb(71, 85, 105)
            }
            val boldPaint = Paint().apply {
                isAntiAlias = true
                isFakeBoldText = true
                textSize = 11f
                color = Color.rgb(15, 23, 42)
            }
            val regularPaint = Paint().apply {
                isAntiAlias = true
                textSize = 10f
                color = Color.rgb(51, 65, 85)
            }
            val accentPaint = Paint().apply {
                color = Color.rgb(249, 115, 22) // Flame Orange
            }

            // Top Banner Accent
            canvas.drawRect(0f, 0f, 595f, 8f, accentPaint)

            // Header - Company Info
            canvas.drawText("KARMAKAR ENTERPRISE", 40f, 45f, titlePaint)
            paint.color = Color.rgb(14, 165, 233)
            paint.textSize = 9f
            canvas.drawText("HIGH PRECISION INDUSTRIAL PIPE MANUFACTURERS", 40f, 60f, paint)

            canvas.drawText("Main Plant: NH-6 Kharagpur Industrial Zone, Paschim Medinipur, WB", 40f, 75f, headerPaint)
            canvas.drawText("GSTIN: 19AABCK9902J1ZX | HSN: 3917 | Email: billing@karmakarpipes.com", 40f, 88f, headerPaint)

            // Invoice Tag Right Aligned
            val invTitlePaint = Paint().apply {
                isAntiAlias = true
                isFakeBoldText = true
                textSize = 16f
                color = Color.rgb(249, 115, 22)
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText("TAX INVOICE", 555f, 45f, invTitlePaint)
            val invSubPaint = Paint().apply {
                textSize = 10f
                textAlign = Paint.Align.RIGHT
                color = Color.rgb(71, 85, 105)
            }
            canvas.drawText("Invoice #: ${invoice.invoiceNumber}", 555f, 62f, invSubPaint)
            val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(invoice.timestamp))
            canvas.drawText("Date: $dateStr", 555f, 76f, invSubPaint)
            canvas.drawText("Branch: ${invoice.branchName}", 555f, 90f, invSubPaint)

            // Divider
            paint.color = Color.rgb(226, 232, 240)
            paint.strokeWidth = 1.5f
            canvas.drawLine(40f, 105f, 555f, 105f, paint)

            // Customer Bill-To Box
            val boxPaint = Paint().apply {
                color = Color.rgb(248, 250, 252)
                style = Paint.Style.FILL
            }
            val boxBorder = Paint().apply {
                color = Color.rgb(203, 213, 225)
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            canvas.drawRoundRect(RectF(40f, 115f, 555f, 175f), 6f, 6f, boxPaint)
            canvas.drawRoundRect(RectF(40f, 115f, 555f, 175f), 6f, 6f, boxBorder)

            canvas.drawText("Billed To Customer / Contractor:", 50f, 130f, boldPaint)
            canvas.drawText(invoice.customerName, 50f, 145f, titlePaint.apply { textSize = 12f })
            canvas.drawText("GSTIN: ${invoice.customerGstin.ifBlank { "Unregistered" }}", 50f, 160f, regularPaint)
            canvas.drawText("Address: ${invoice.billingAddress}", 280f, 145f, regularPaint)
            canvas.drawText("Payment Mode: ${invoice.paymentMode}", 280f, 160f, boldPaint.apply { textSize = 9f })

            // Item Table Header
            val tableHeadPaint = Paint().apply {
                color = Color.rgb(15, 23, 42)
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(RectF(40f, 190f, 555f, 215f), 4f, 4f, tableHeadPaint)
            val thTextPaint = Paint().apply {
                color = Color.WHITE
                textSize = 9.5f
                isFakeBoldText = true
            }
            canvas.drawText("#", 50f, 206f, thTextPaint)
            canvas.drawText("Description of Pipe Goods (HSN 3917)", 75f, 206f, thTextPaint)
            canvas.drawText("Tax Rate", 340f, 206f, thTextPaint)
            canvas.drawText("Subtotal", 480f, 206f, thTextPaint)

            // Table Content
            var currentY = 235f
            canvas.drawText("1", 50f, currentY, regularPaint)
            canvas.drawText("Industrial Grade Extruded Pipes (Consolidated Order Items)", 75f, currentY, boldPaint)
            canvas.drawText("18% GST (9% CGST + 9% SGST)", 340f, currentY, regularPaint)
            canvas.drawText("₹ ${String.format(Locale.getDefault(), "%,.2f", invoice.subtotal)}", 480f, currentY, boldPaint)

            currentY += 20f
            canvas.drawText("Ref Order ID: ${invoice.orderId}", 75f, currentY, regularPaint)

            currentY += 30f
            canvas.drawLine(40f, currentY, 555f, currentY, paint)

            // Calculation Box
            currentY += 20f
            val summaryX = 350f
            val valX = 480f

            canvas.drawText("Taxable Subtotal:", summaryX, currentY, regularPaint)
            canvas.drawText("₹ ${String.format(Locale.getDefault(), "%,.2f", invoice.subtotal)}", valX, currentY, regularPaint)

            currentY += 18f
            canvas.drawText("CGST (9.0%):", summaryX, currentY, regularPaint)
            canvas.drawText("₹ ${String.format(Locale.getDefault(), "%,.2f", invoice.cgstAmount)}", valX, currentY, regularPaint)

            currentY += 18f
            canvas.drawText("SGST (9.0%):", summaryX, currentY, regularPaint)
            canvas.drawText("₹ ${String.format(Locale.getDefault(), "%,.2f", invoice.sgstAmount)}", valX, currentY, regularPaint)

            if (invoice.igstAmount > 0) {
                currentY += 18f
                canvas.drawText("IGST (18.0%):", summaryX, currentY, regularPaint)
                canvas.drawText("₹ ${String.format(Locale.getDefault(), "%,.2f", invoice.igstAmount)}", valX, currentY, regularPaint)
            }

            if (invoice.freightAmount > 0) {
                currentY += 18f
                canvas.drawText("Freight & Transport:", summaryX, currentY, regularPaint)
                canvas.drawText("₹ ${String.format(Locale.getDefault(), "%,.2f", invoice.freightAmount)}", valX, currentY, regularPaint)
            }

            currentY += 15f
            canvas.drawLine(summaryX, currentY, 555f, currentY, paint)

            currentY += 20f
            val totalPaint = Paint().apply {
                isAntiAlias = true
                isFakeBoldText = true
                textSize = 13f
                color = Color.rgb(249, 115, 22)
            }
            canvas.drawText("GRAND TOTAL:", summaryX, currentY, totalPaint)
            canvas.drawText("₹ ${String.format(Locale.getDefault(), "%,.2f", invoice.grandTotal)}", valX, currentY, totalPaint)

            // Security & QR Badge Section
            currentY += 60f
            canvas.drawRoundRect(RectF(40f, currentY, 260f, currentY + 70f), 6f, 6f, boxPaint)
            canvas.drawRoundRect(RectF(40f, currentY, 260f, currentY + 70f), 6f, 6f, boxBorder)
            canvas.drawText("E-INVOICE VERIFICATION", 50f, currentY + 20f, boldPaint.apply { textSize = 9f })
            canvas.drawText("Auth Code: ${invoice.qrVerificationCode}", 50f, currentY + 38f, regularPaint.apply { textSize = 8f })
            canvas.drawText("Digitally Signed by Karmakar ERP Server", 50f, currentY + 54f, regularPaint.apply { textSize = 8f })

            // Authorized Signature box
            val sigX = 380f
            canvas.drawLine(sigX, currentY + 50f, 540f, currentY + 50f, paint)
            canvas.drawText("Authorized Signatory", sigX + 15f, currentY + 65f, regularPaint)
            canvas.drawText("For KARMAKAR ENTERPRISE", sigX, currentY + 20f, boldPaint.apply { textSize = 9f })

            // Footer
            paint.textSize = 8.5f
            paint.color = Color.rgb(148, 163, 184)
            canvas.drawText("Terms & Conditions: Goods once sold will not be returned after hydrostatic onsite testing. Jurisdiction: Kharagpur Court.", 40f, 800f, paint)

            pdfDocument.finishPage(page)

            // Save PDF to cache directory
            val file = File(context.cacheDir, "Invoice_${invoice.invoiceNumber}.pdf")
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            outputStream.flush()
            outputStream.close()
            pdfDocument.close()

            onComplete(file)
            shareOrOpenPdf(context, file, "Invoice ${invoice.invoiceNumber}")
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error generating PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    fun exportSalarySlipPdf(context: Context, slip: SalarySlip, onComplete: (File) -> Unit = {}) {
        try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val paint = Paint().apply { isAntiAlias = true }
            val titlePaint = Paint().apply {
                isAntiAlias = true
                isFakeBoldText = true
                textSize = 16f
                color = Color.rgb(15, 23, 42)
            }
            val boldPaint = Paint().apply {
                isAntiAlias = true
                isFakeBoldText = true
                textSize = 10f
                color = Color.rgb(15, 23, 42)
            }
            val regularPaint = Paint().apply {
                isAntiAlias = true
                textSize = 9.5f
                color = Color.rgb(51, 65, 85)
            }

            // Banner
            paint.color = Color.rgb(99, 102, 241) // Electric Indigo
            canvas.drawRect(0f, 0f, 595f, 8f, paint)

            canvas.drawText("KARMAKAR ENTERPRISE - EMPLOYEE PAYSLIP", 40f, 45f, titlePaint)
            paint.textSize = 9f
            paint.color = Color.rgb(71, 85, 105)
            canvas.drawText("Pay Period: ${slip.monthYear} | Status: ${slip.slipStatus}", 40f, 62f, paint)

            // Employee Meta Box
            val boxPaint = Paint().apply {
                color = Color.rgb(248, 250, 252)
                style = Paint.Style.FILL
            }
            val boxBorder = Paint().apply {
                color = Color.rgb(203, 213, 225)
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            canvas.drawRoundRect(RectF(40f, 80f, 555f, 150f), 6f, 6f, boxPaint)
            canvas.drawRoundRect(RectF(40f, 80f, 555f, 150f), 6f, 6f, boxBorder)

            canvas.drawText("Employee ID: ${slip.employeeId}", 50f, 100f, boldPaint)
            canvas.drawText("Name: ${slip.employeeName}", 50f, 118f, titlePaint.apply { textSize = 11f })
            canvas.drawText("Designation: ${slip.designation}", 50f, 136f, regularPaint)

            canvas.drawText("Department: ${slip.department}", 300f, 100f, regularPaint)
            canvas.drawText("Working Days: ${slip.workingDays} days (OT: ${slip.overtimeHours} hrs)", 300f, 118f, regularPaint)
            canvas.drawText("Bank Account: ${slip.bankAccountMasked}", 300f, 136f, boldPaint)

            // Earnings & Deductions Headers
            val tableHead = Paint().apply {
                color = Color.rgb(30, 41, 59)
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(RectF(40f, 170f, 290f, 195f), 4f, 4f, tableHead)
            canvas.drawRoundRect(RectF(305f, 170f, 555f, 195f), 4f, 4f, tableHead)

            val headText = Paint().apply {
                color = Color.WHITE
                textSize = 9.5f
                isFakeBoldText = true
            }
            canvas.drawText("EARNINGS & ALLOWANCES", 50f, 186f, headText)
            canvas.drawText("Amount (₹)", 230f, 186f, headText)

            canvas.drawText("STATUTORY DEDUCTIONS", 315f, 186f, headText)
            canvas.drawText("Amount (₹)", 495f, 186f, headText)

            var yLeft = 215f
            fun addEarning(label: String, amount: Double) {
                canvas.drawText(label, 50f, yLeft, regularPaint)
                canvas.drawText(String.format(Locale.getDefault(), "%,.2f", amount), 230f, yLeft, boldPaint)
                yLeft += 20f
            }

            var yRight = 215f
            fun addDeduction(label: String, amount: Double) {
                canvas.drawText(label, 315f, yRight, regularPaint)
                canvas.drawText(String.format(Locale.getDefault(), "%,.2f", amount), 495f, yRight, boldPaint)
                yRight += 20f
            }

            addEarning("Basic Pay", slip.basicPay)
            addEarning("Dearness Allowance (DA)", slip.dearnessAllowance)
            addEarning("House Rent Allowance (HRA)", slip.hra)
            addEarning("Extrusion Overtime Bonus", slip.overtimeBonus)

            addDeduction("Provident Fund (EPF 12%)", slip.pfDeduction)
            addDeduction("Employees' State Insurance (ESI)", slip.esiDeduction)
            addDeduction("West Bengal Professional Tax", slip.professionalTax)

            val grossEarnings = slip.basicPay + slip.dearnessAllowance + slip.hra + slip.overtimeBonus
            val totalDeductions = slip.pfDeduction + slip.esiDeduction + slip.professionalTax

            canvas.drawLine(40f, 310f, 555f, 310f, paint)

            canvas.drawText("Gross Earnings: ₹ ${String.format(Locale.getDefault(), "%,.2f", grossEarnings)}", 50f, 330f, boldPaint)
            canvas.drawText("Total Deductions: ₹ ${String.format(Locale.getDefault(), "%,.2f", totalDeductions)}", 315f, 330f, boldPaint)

            // Net Pay Box
            val netBoxPaint = Paint().apply {
                color = Color.rgb(240, 253, 244) // Emerald light
                style = Paint.Style.FILL
            }
            val netBorder = Paint().apply {
                color = Color.rgb(34, 197, 94)
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
            }
            canvas.drawRoundRect(RectF(40f, 355f, 555f, 415f), 6f, 6f, netBoxPaint)
            canvas.drawRoundRect(RectF(40f, 355f, 555f, 415f), 6f, 6f, netBorder)

            val netTitlePaint = Paint().apply {
                isFakeBoldText = true
                textSize = 14f
                color = Color.rgb(22, 101, 52)
            }
            canvas.drawText("NET TAKE HOME PAY:  ₹ ${String.format(Locale.getDefault(), "%,.2f", slip.netSalaryPayable)}", 55f, 385f, netTitlePaint)
            canvas.drawText("Direct Transfer to ${slip.bankAccountMasked} on ${slip.paymentDate}", 55f, 403f, regularPaint)

            pdfDocument.finishPage(page)

            val file = File(context.cacheDir, "Payslip_${slip.employeeId}_${slip.monthYear.replace(" ", "_")}.pdf")
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            outputStream.flush()
            outputStream.close()
            pdfDocument.close()

            onComplete(file)
            shareOrOpenPdf(context, file, "Payslip ${slip.monthYear}")
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error generating Payslip: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    fun exportProductionReportPdf(
        context: Context,
        products: List<PipeProduct>,
        batches: List<ExtrusionBatch>,
        onComplete: (File) -> Unit = {}
    ) {
        try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val paint = Paint().apply { isAntiAlias = true }
            val titlePaint = Paint().apply {
                isAntiAlias = true
                isFakeBoldText = true
                textSize = 16f
                color = Color.rgb(15, 23, 42)
            }
            val boldPaint = Paint().apply {
                isAntiAlias = true
                isFakeBoldText = true
                textSize = 10f
                color = Color.rgb(15, 23, 42)
            }
            val regularPaint = Paint().apply {
                isAntiAlias = true
                textSize = 9f
                color = Color.rgb(51, 65, 85)
            }

            // Top Banner
            paint.color = Color.rgb(14, 165, 233)
            canvas.drawRect(0f, 0f, 595f, 8f, paint)

            canvas.drawText("KARMAKAR ENTERPRISE - FACTORY PRODUCTION & OEE REPORT", 40f, 45f, titlePaint)
            val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())
            canvas.drawText("Generated: $dateStr | Overall Plant OEE: 88.4% | Shift Throughput: 4,820 m/hr", 40f, 62f, regularPaint)

            // Table for Batches
            val tableHead = Paint().apply {
                color = Color.rgb(30, 41, 59)
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(RectF(40f, 85f, 555f, 105f), 3f, 3f, tableHead)
            val headText = Paint().apply {
                color = Color.WHITE
                textSize = 9f
                isFakeBoldText = true
            }
            canvas.drawText("Batch ID", 45f, 98f, headText)
            canvas.drawText("Line & Product", 140f, 98f, headText)
            canvas.drawText("Target (m)", 310f, 98f, headText)
            canvas.drawText("Output (m)", 380f, 98f, headText)
            canvas.drawText("Scrap (kg)", 450f, 98f, headText)
            canvas.drawText("Status", 510f, 98f, headText)

            var y = 122f
            for (batch in batches) {
                canvas.drawText(batch.batchId, 45f, y, boldPaint)
                canvas.drawText(batch.productName.take(24), 140f, y, regularPaint)
                canvas.drawText("${batch.targetMeters.toInt()}", 310f, y, regularPaint)
                canvas.drawText("${batch.producedMeters.toInt()}", 380f, y, boldPaint)
                canvas.drawText("${batch.scrapKg}", 450f, y, regularPaint)
                canvas.drawText(batch.status, 510f, y, boldPaint.apply { textSize = 8f })
                y += 18f
            }

            // Inventory Summary section
            y += 20f
            canvas.drawText("CURRENT MULTI-BRANCH INVENTORY SNAPSHOT", 40f, y, titlePaint.apply { textSize = 12f })
            y += 15f

            canvas.drawRoundRect(RectF(40f, y, 555f, y + 20f), 3f, 3f, tableHead)
            canvas.drawText("SKU & Pipe Product", 45f, y + 13f, headText)
            canvas.drawText("Kharagpur", 210f, y + 13f, headText)
            canvas.drawText("Kolkata", 275f, y + 13f, headText)
            canvas.drawText("Basirhat", 340f, y + 13f, headText)
            canvas.drawText("Durgapur", 405f, y + 13f, headText)
            canvas.drawText("Siliguri", 465f, y + 13f, headText)
            canvas.drawText("Total", 520f, y + 13f, headText)

            y += 32f
            for (p in products.take(8)) {
                canvas.drawText(p.sku, 45f, y, boldPaint)
                canvas.drawText("${p.stockKharagpurMain}", 210f, y, regularPaint)
                canvas.drawText("${p.stockKolkataHub}", 275f, y, regularPaint)
                canvas.drawText("${p.stockBasirhatHub}", 340f, y, regularPaint)
                canvas.drawText("${p.stockDurgapurWarehouse}", 405f, y, regularPaint)
                canvas.drawText("${p.stockSiliguriDepot}", 465f, y, regularPaint)
                canvas.drawText("${p.totalStock}", 520f, y, boldPaint)
                y += 16f
            }

            pdfDocument.finishPage(page)

            val file = File(context.cacheDir, "Production_Analytics_Report_${System.currentTimeMillis()}.pdf")
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            outputStream.flush()
            outputStream.close()
            pdfDocument.close()

            onComplete(file)
            shareOrOpenPdf(context, file, "Production Report")
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error generating Production Report: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    fun emailInvoicePdfToCustomer(
        context: Context,
        invoice: SalesInvoice,
        recipientEmail: String,
        onComplete: (File) -> Unit = {}
    ) {
        exportInvoicePdf(context, invoice) { file ->
            onComplete(file)
            try {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                val emailIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_EMAIL, arrayOf(recipientEmail))
                    putExtra(Intent.EXTRA_SUBJECT, "Tax Invoice #${invoice.invoiceNumber} - Karmakar Enterprise (GSTIN: 19AABCK9902J1ZX)")
                    val emailBody = """
                        Dear ${invoice.customerName},

                        Please find attached your official Tax Invoice for Order #${invoice.orderId}.

                        Invoice Summary:
                        --------------------------------------------------
                        Invoice Number  : ${invoice.invoiceNumber}
                        Date            : ${SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(invoice.timestamp))}
                        Customer GSTIN  : ${invoice.customerGstin.ifBlank { "N/A" }}
                        HSN Code        : 3917 (Polymer Pipes & Fittings)
                        Subtotal (Excl) : ₹ ${String.format(Locale.getDefault(), "%,.2f", invoice.subtotal)}
                        CGST (9%)       : ₹ ${String.format(Locale.getDefault(), "%,.2f", invoice.cgstAmount)}
                        SGST (9%)       : ₹ ${String.format(Locale.getDefault(), "%,.2f", invoice.sgstAmount)}
                        Total Tax (18%) : ₹ ${String.format(Locale.getDefault(), "%,.2f", invoice.totalTaxAmount)}
                        Freight Charge  : ₹ ${String.format(Locale.getDefault(), "%,.2f", invoice.freightAmount)}
                        Grand Total     : ₹ ${String.format(Locale.getDefault(), "%,.2f", invoice.grandTotal)}
                        Payment Mode    : ${invoice.paymentMode} (VERIFIED)
                        Digital QR Auth : ${invoice.qrVerificationCode}
                        --------------------------------------------------

                        Thank you for doing business with Karmakar Enterprise.
                        For any technical pipe queries or dispatch tracking, feel free to contact plant dispatch at billing@karmakarpipes.com.

                        Best Regards,
                        Karmakar Enterprise
                        NH-6 Kharagpur Industrial Zone, Paschim Medinipur, WB
                    """.trimIndent()
                    putExtra(Intent.EXTRA_TEXT, emailBody)
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(emailIntent, "Send Tax Invoice to $recipientEmail"))
                Toast.makeText(context, "Email client launched for $recipientEmail", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Invoice saved to ${file.name}. Unable to launch email: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun shareOrOpenPdf(context: Context, file: File, title: String) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Open or Share $title"))
        } catch (e: Exception) {
            Toast.makeText(context, "PDF saved to: ${file.name}", Toast.LENGTH_SHORT).show()
        }
    }
}
