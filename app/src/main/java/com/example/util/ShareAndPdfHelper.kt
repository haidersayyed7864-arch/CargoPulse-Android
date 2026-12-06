package com.example.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.InvoiceEntity
import com.example.data.model.QuotationEntity
import java.io.File
import java.io.FileOutputStream

object ShareAndPdfHelper {

    fun buildQuotationWhatsAppText(q: QuotationEntity): String {
        val subtotal = q.baseFreightInr + q.loadingChargesInr + q.docketChargesInr
        val gstAmount = subtotal * (q.gstPercent / 100.0)
        return buildString {
            appendLine("*CARGOPULSE FREIGHT QUOTATION*")
            appendLine("Quote No: *${q.quoteNumber}* (${q.status.label})")
            appendLine("Client: ${q.clientName}")
            if (q.clientPhone.isNotBlank()) appendLine("Contact: ${q.clientPhone}")
            appendLine("Route: *${q.originCity}* → *${q.destinationCity}*")
            appendLine("Cargo: ${q.cargoType} (${formatWeightKg(q.weightKg)})")
            appendLine("────────────────────────")
            appendLine("Base Freight (${formatInr(q.ratePerKgInr)}/kg): ${formatInr(q.baseFreightInr)}")
            appendLine("Loading / Handling: ${formatInr(q.loadingChargesInr)}")
            appendLine("Docket / LR Charges: ${formatInr(q.docketChargesInr)}")
            appendLine("GST (${q.gstPercent.toInt()}%): ${formatInr(gstAmount)}")
            appendLine("*Estimated Total: ${formatInr(q.totalAmountInr)}*")
            appendLine("────────────────────────")
            appendLine("Valid Until: ${q.validUntilLabel}")
            if (q.notes.isNotBlank()) appendLine("Note: ${q.notes}")
            append("Generated offline via CargoPulse")
        }
    }

    fun buildInvoiceWhatsAppText(inv: InvoiceEntity): String {
        val balance = (inv.totalInr - inv.paidInr).coerceAtLeast(0.0)
        return buildString {
            appendLine("*CARGOPULSE TAX INVOICE*")
            appendLine("Invoice No: *${inv.invoiceNumber}*")
            appendLine("AWB / Ref: ${inv.shipmentAwb}")
            appendLine("Billed To: *${inv.clientName}*")
            appendLine("GSTIN: ${inv.clientGstin}")
            appendLine("Route: ${inv.originToDest}")
            appendLine("────────────────────────")
            appendLine("Freight Subtotal: ${formatInr(inv.subtotalInr)}")
            appendLine("GST (${inv.gstPercent.toInt()}%): ${formatInr(inv.gstAmountInr)}")
            appendLine("*Grand Total: ${formatInr(inv.totalInr)}*")
            appendLine("Paid Amount: ${formatInr(inv.paidInr)}")
            appendLine("*Balance Due: ${formatInr(balance)}*")
            appendLine("Status: *${inv.paymentStatus.label}* | Due: ${inv.dueDateLabel}")
            append("Generated offline via CargoPulse")
        }
    }

    fun shareTextViaNativeSheet(context: Context, chooserTitle: String, message: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        context.startActivity(chooser)
    }

    fun exportQuotationPdfAndShare(context: Context, quotation: QuotationEntity): Result<File> {
        return runCatching {
            val file = createPdfFile(context, "${quotation.quoteNumber}.pdf") { canvas, width, height ->
                drawQuotationPage(canvas, width, height, quotation)
            }
            sharePdfFile(context, file, "Share Quotation PDF (${quotation.quoteNumber})")
            file
        }
    }

    fun exportInvoicePdfAndShare(context: Context, invoice: InvoiceEntity): Result<File> {
        return runCatching {
            val file = createPdfFile(context, "${invoice.invoiceNumber}.pdf") { canvas, width, height ->
                drawInvoicePage(canvas, width, height, invoice)
            }
            sharePdfFile(context, file, "Share Invoice PDF (${invoice.invoiceNumber})")
            file
        }
    }

    fun printQuotationPreview(context: Context, quotation: QuotationEntity): Boolean {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return false
        val jobName = "CargoPulse_${quotation.quoteNumber}"
        printManager.print(
            jobName,
            CargoPulsePrintAdapter(context, jobName) { canvas, width, height ->
                drawQuotationPage(canvas, width, height, quotation)
            },
            PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .build()
        )
        return true
    }

    fun printInvoicePreview(context: Context, invoice: InvoiceEntity): Boolean {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return false
        val jobName = "CargoPulse_${invoice.invoiceNumber}"
        printManager.print(
            jobName,
            CargoPulsePrintAdapter(context, jobName) { canvas, width, height ->
                drawInvoicePage(canvas, width, height, invoice)
            },
            PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .build()
        )
        return true
    }

    private fun createPdfFile(
        context: Context,
        fileName: String,
        drawer: (Canvas, Int, Int) -> Unit
    ): File {
        val pdfDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val outFile = File(pdfDir, fileName)
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        drawer(page.canvas, pageInfo.pageWidth, pageInfo.pageHeight)
        document.finishPage(page)
        FileOutputStream(outFile).use { stream ->
            document.writeTo(stream)
        }
        document.close()
        return outFile
    }

    private fun sharePdfFile(context: Context, file: File, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        context.startActivity(chooser)
    }

    private class CargoPulsePrintAdapter(
        private val context: Context,
        private val docName: String,
        private val drawer: (Canvas, Int, Int) -> Unit
    ) : PrintDocumentAdapter() {
        private var pdfDocument: PrintedPdfDocument? = null

        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback,
            extras: Bundle?
        ) {
            pdfDocument = PrintedPdfDocument(context, newAttributes)
            if (cancellationSignal?.isCanceled == true) {
                callback.onLayoutCancelled()
                return
            }
            val info = PrintDocumentInfo.Builder("$docName.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(1)
                .build()
            callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>?,
            destination: ParcelFileDescriptor,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback
        ) {
            val doc = pdfDocument ?: return
            val page = doc.startPage(0)
            if (cancellationSignal?.isCanceled == true) {
                callback.onWriteCancelled()
                doc.close()
                pdfDocument = null
                return
            }
            drawer(page.canvas, page.info.pageWidth, page.info.pageHeight)
            doc.finishPage(page)
            try {
                FileOutputStream(destination.fileDescriptor).use { out ->
                    doc.writeTo(out)
                }
                callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) {
                callback.onWriteFailed(e.message)
            } finally {
                doc.close()
                pdfDocument = null
            }
        }
    }

    private fun drawQuotationPage(canvas: Canvas, width: Int, height: Int, q: QuotationEntity) {
        val margin = 40f
        val rightEdge = width - margin
        val navyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0B2D49") }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E86A17") }
        val lightBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F4F6F9") }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D9E0E8")
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }
        val titleWhite = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subWhite = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD6E2")
            textSize = 10.5f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5C6B7A")
            textSize = 10f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111D2C")
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D2B3A")
            textSize = 11f
        }
        val rightBodyPaint = Paint(bodyPaint).apply { textAlign = Paint.Align.RIGHT }
        val totalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B2D49")
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }

        // Header Banner
        canvas.drawRect(0f, 0f, width.toFloat(), 96f, navyPaint)
        canvas.drawRect(0f, 96f, width.toFloat(), 101f, accentPaint)
        canvas.drawText("CARGOPULSE LOGISTICS", margin, 42f, titleWhite)
        canvas.drawText("FREIGHT QUOTATION • INDIAN DOMESTIC CARGO", margin, 64f, subWhite)

        val rightBadge = Paint(titleWhite).apply {
            textAlign = Paint.Align.RIGHT
            textSize = 15f
        }
        canvas.drawText(q.quoteNumber, rightEdge, 44f, rightBadge)
        val rightDate = Paint(subWhite).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("Date: ${formatDateShort(q.createdAtMillis)}", rightEdge, 64f, rightDate)

        var y = 132f
        // Client & Route card
        canvas.drawRoundRect(margin, y, rightEdge, y + 106f, 8f, 8f, lightBoxPaint)
        canvas.drawRoundRect(margin, y, rightEdge, y + 106f, 8f, 8f, borderPaint)

        canvas.drawText("PREPARED FOR", margin + 16f, y + 22f, labelPaint)
        canvas.drawText(q.clientName, margin + 16f, y + 40f, valuePaint)
        canvas.drawText("Contact: ${q.clientPhone.ifBlank { "N/A" }}", margin + 16f, y + 58f, bodyPaint)
        canvas.drawText("Cargo: ${q.cargoType} (${formatWeightKg(q.weightKg)})", margin + 16f, y + 76f, bodyPaint)
        canvas.drawText("Status: ${q.status.label}   |   Valid Until: ${q.validUntilLabel}", margin + 16f, y + 94f, labelPaint)

        val midX = width * 0.56f
        canvas.drawText("LANE / CORRIDOR", midX, y + 22f, labelPaint)
        canvas.drawText("${q.originCity} →", midX, y + 42f, valuePaint)
        canvas.drawText(q.destinationCity, midX, y + 60f, valuePaint)
        canvas.drawText("Rate: ${formatInr(q.ratePerKgInr)} / kg", midX, y + 84f, bodyPaint)

        y += 134f
        // Table Header
        canvas.drawRect(margin, y, rightEdge, y + 28f, navyPaint)
        val tblHdr = Paint(subWhite).apply {
            color = Color.WHITE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("PARTICULARS", margin + 12f, y + 18f, tblHdr)
        val tblHdrRight = Paint(tblHdr).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("AMOUNT (INR)", rightEdge - 12f, y + 18f, tblHdrRight)

        y += 28f
        val subtotal = q.baseFreightInr + q.loadingChargesInr + q.docketChargesInr
        val gstAmount = subtotal * (q.gstPercent / 100.0)
        val rows = listOf(
            "Base Freight (${formatWeightKg(q.weightKg)} @ ${formatInr(q.ratePerKgInr)}/kg)" to formatInr(q.baseFreightInr),
            "Loading & Unloading Handling" to formatInr(q.loadingChargesInr),
            "Docket / LR Documentation Charges" to formatInr(q.docketChargesInr),
            "Taxable Freight Subtotal" to formatInr(subtotal),
            "GST (${q.gstPercent.toInt()}%)" to formatInr(gstAmount)
        )
        rows.forEachIndexed { idx, (label, amount) ->
            val rowTop = y + idx * 34f
            if (idx % 2 == 1) {
                canvas.drawRect(margin, rowTop, rightEdge, rowTop + 34f, lightBoxPaint)
            }
            canvas.drawLine(margin, rowTop + 34f, rightEdge, rowTop + 34f, borderPaint)
            canvas.drawText(label, margin + 12f, rowTop + 21f, bodyPaint)
            canvas.drawText(amount, rightEdge - 12f, rowTop + 21f, rightBodyPaint)
        }

        y += rows.size * 34f + 16f
        canvas.drawRoundRect(margin, y, rightEdge, y + 44f, 6f, 6f, lightBoxPaint)
        canvas.drawRoundRect(margin, y, rightEdge, y + 44f, 6f, 6f, borderPaint)
        canvas.drawText("GRAND TOTAL QUOTED", margin + 14f, y + 27f, valuePaint)
        canvas.drawText(formatInr(q.totalAmountInr), rightEdge - 14f, y + 27f, totalPaint)

        y += 72f
        if (q.notes.isNotBlank()) {
            canvas.drawText("TERMS & OPERATIONAL NOTES", margin, y, labelPaint)
            canvas.drawText(q.notes, margin, y + 20f, bodyPaint)
        }

        // Footer
        canvas.drawLine(margin, height - 64f, rightEdge, height - 64f, borderPaint)
        canvas.drawText("CargoPulse Offline Dispatch Desk • Subject to standard carrier terms & conditions.", margin, height - 42f, labelPaint)
    }

    private fun drawInvoicePage(canvas: Canvas, width: Int, height: Int, inv: InvoiceEntity) {
        val margin = 40f
        val rightEdge = width - margin
        val navyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0B2D49") }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#12805C") }
        val lightBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F4F6F9") }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D9E0E8")
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }
        val titleWhite = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subWhite = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD6E2")
            textSize = 10.5f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5C6B7A")
            textSize = 10f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111D2C")
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D2B3A")
            textSize = 11f
        }
        val rightBodyPaint = Paint(bodyPaint).apply { textAlign = Paint.Align.RIGHT }
        val totalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B2D49")
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }

        canvas.drawRect(0f, 0f, width.toFloat(), 96f, navyPaint)
        canvas.drawRect(0f, 96f, width.toFloat(), 101f, accentPaint)
        canvas.drawText("CARGOPULSE LOGISTICS", margin, 42f, titleWhite)
        canvas.drawText("TAX INVOICE • GOODS TRANSPORT AGENCY", margin, 64f, subWhite)

        val rightBadge = Paint(titleWhite).apply {
            textAlign = Paint.Align.RIGHT
            textSize = 15f
        }
        canvas.drawText(inv.invoiceNumber, rightEdge, 44f, rightBadge)
        val rightDate = Paint(subWhite).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("Issued: ${formatDateShort(inv.createdAtMillis)}", rightEdge, 64f, rightDate)

        var y = 132f
        canvas.drawRoundRect(margin, y, rightEdge, y + 106f, 8f, 8f, lightBoxPaint)
        canvas.drawRoundRect(margin, y, rightEdge, y + 106f, 8f, 8f, borderPaint)

        canvas.drawText("BILLED TO", margin + 16f, y + 22f, labelPaint)
        canvas.drawText(inv.clientName, margin + 16f, y + 40f, valuePaint)
        canvas.drawText("Client GSTIN: ${inv.clientGstin}", margin + 16f, y + 58f, bodyPaint)
        canvas.drawText("AWB / Consignment Ref: ${inv.shipmentAwb}", margin + 16f, y + 76f, bodyPaint)
        canvas.drawText("Payment Status: ${inv.paymentStatus.label}", margin + 16f, y + 94f, labelPaint)

        val midX = width * 0.58f
        canvas.drawText("CONSIGNMENT ROUTE", midX, y + 22f, labelPaint)
        canvas.drawText(inv.originToDest, midX, y + 42f, valuePaint)
        canvas.drawText("Due Date: ${inv.dueDateLabel}", midX, y + 66f, bodyPaint)

        y += 134f
        canvas.drawRect(margin, y, rightEdge, y + 28f, navyPaint)
        val tblHdr = Paint(subWhite).apply {
            color = Color.WHITE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("DESCRIPTION", margin + 12f, y + 18f, tblHdr)
        val tblHdrRight = Paint(tblHdr).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("AMOUNT (INR)", rightEdge - 12f, y + 18f, tblHdrRight)

        y += 28f
        val balance = (inv.totalInr - inv.paidInr).coerceAtLeast(0.0)
        val rows = listOf(
            "Freight & Cargo Transport (${inv.originToDest})" to formatInr(inv.subtotalInr),
            "GST (${inv.gstPercent.toInt()}%)" to formatInr(inv.gstAmountInr),
            "Invoice Grand Total" to formatInr(inv.totalInr),
            "Amount Received / Paid" to formatInr(inv.paidInr)
        )
        rows.forEachIndexed { idx, (label, amount) ->
            val rowTop = y + idx * 34f
            if (idx % 2 == 1) {
                canvas.drawRect(margin, rowTop, rightEdge, rowTop + 34f, lightBoxPaint)
            }
            canvas.drawLine(margin, rowTop + 34f, rightEdge, rowTop + 34f, borderPaint)
            canvas.drawText(label, margin + 12f, rowTop + 21f, bodyPaint)
            canvas.drawText(amount, rightEdge - 12f, rowTop + 21f, rightBodyPaint)
        }

        y += rows.size * 34f + 16f
        canvas.drawRoundRect(margin, y, rightEdge, y + 44f, 6f, 6f, lightBoxPaint)
        canvas.drawRoundRect(margin, y, rightEdge, y + 44f, 6f, 6f, borderPaint)
        canvas.drawText("NET BALANCE PAYABLE", margin + 14f, y + 27f, valuePaint)
        canvas.drawText(formatInr(balance), rightEdge - 14f, y + 27f, totalPaint)

        canvas.drawLine(margin, height - 64f, rightEdge, height - 64f, borderPaint)
        canvas.drawText("This is a computer-generated GST freight invoice from CargoPulse (Offline Local Store).", margin, height - 42f, labelPaint)
    }
}
