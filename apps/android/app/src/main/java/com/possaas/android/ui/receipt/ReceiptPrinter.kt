package com.possaas.android.ui.receipt

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import com.possaas.android.domain.model.Order
import com.possaas.android.domain.model.StoreSettings
import com.possaas.android.domain.receipt.ReceiptFormatter
import java.io.FileOutputStream

object ReceiptPrinter {

    fun printReceipt(context: Context, order: Order, settings: StoreSettings) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "Struk_${order.invoiceNumber}"
        val adapter = ReceiptPrintDocumentAdapter(context, order, settings)
        val attributes = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A5)
            .setColorMode(PrintAttributes.COLOR_MODE_MONOCHROME)
            .build()
        printManager.print(jobName, adapter, attributes)
    }

    private class ReceiptPrintDocumentAdapter(
        private val context: Context,
        private val order: Order,
        private val settings: StoreSettings
    ) : PrintDocumentAdapter() {

        private var pdfDocument: PrintedPdfDocument? = null
        private val receiptLines: List<String> by lazy {
            ReceiptFormatter.formatPlainText(order, settings, lineWidth = 40).lines()
        }
        private var linesPerPage = 45
        private var totalPages = 1

        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback,
            extras: Bundle?
        ) {
            pdfDocument?.close()
            pdfDocument = PrintedPdfDocument(context, newAttributes)

            if (cancellationSignal?.isCanceled == true) {
                callback.onLayoutCancelled()
                return
            }

            val pageHeightPts = (newAttributes.mediaSize?.heightMils ?: 8268) * 72f / 1000f
            val usableHeight = (pageHeightPts - 48f).coerceAtLeast(120f)
            val lineHeight = 14f
            linesPerPage = (usableHeight / lineHeight).toInt().coerceAtLeast(10)
            totalPages = ((receiptLines.size + linesPerPage - 1) / linesPerPage).coerceAtLeast(1)

            val info = PrintDocumentInfo.Builder("Struk_${order.invoiceNumber}.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(totalPages)
                .build()

            callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>,
            destination: ParcelFileDescriptor,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback
        ) {
            val doc = pdfDocument ?: run {
                callback.onWriteFailed("PDF document not initialized")
                return
            }

            val paint = Paint().apply {
                color = Color.BLACK
                textSize = 10.5f
                typeface = Typeface.MONOSPACE
                isAntiAlias = true
            }

            for (pageIndex in 0 until totalPages) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onWriteCancelled()
                    doc.close()
                    pdfDocument = null
                    return
                }

                val page = doc.startPage(pageIndex)
                val canvas = page.canvas
                val startLine = pageIndex * linesPerPage
                val endLine = minOf(startLine + linesPerPage, receiptLines.size)

                var y = 32f
                val x = 24f
                for (i in startLine until endLine) {
                    canvas.drawText(receiptLines[i], x, y, paint)
                    y += 14f
                }
                doc.finishPage(page)
            }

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
}
