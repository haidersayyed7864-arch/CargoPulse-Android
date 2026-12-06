package com.example.data.local

import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceStatus
import com.example.data.model.PorterExpenseEntity
import com.example.data.model.QuotationEntity
import com.example.data.model.QuotationStatus
import com.example.data.model.ShipmentEntity
import com.example.data.model.ShipmentStatus

object SampleLogisticsSeed {

    private const val HOUR = 3_600_000L
    private const val DAY = 86_400_000L

    fun sampleShipments(now: Long = System.currentTimeMillis()): List<ShipmentEntity> = listOf(
        ShipmentEntity(
            awbNumber = "CP-MUM-8492",
            customerName = "Reliance Retail Hub",
            customerPhone = "+91 98204 51290",
            originCity = "Mumbai (Bhiwandi)",
            destinationCity = "Pune (Chakan)",
            cargoDescription = "24 Cartons • FMCG Consumer Goods",
            weightKg = 420.0,
            packagesCount = 24,
            freightAmountInr = 14800.0,
            paymentMode = "Credit",
            status = ShipmentStatus.OUT_FOR_DELIVERY,
            vehicleOrDriver = "MH-04-DK-9182 • Rajesh Patil",
            createdAtMillis = now - 2 * HOUR
        ),
        ShipmentEntity(
            awbNumber = "CP-DEL-7310",
            customerName = "Bharat Electronics Ltd",
            customerPhone = "+91 98112 78430",
            originCity = "Delhi (Okhla)",
            destinationCity = "Bengaluru (Peenya)",
            cargoDescription = "12 Wooden Crates • Industrial PCBs",
            weightKg = 680.0,
            packagesCount = 12,
            freightAmountInr = 38500.0,
            paymentMode = "Paid",
            status = ShipmentStatus.IN_TRANSIT,
            vehicleOrDriver = "DL-1L-AB-8834 • Harpreet Gill",
            createdAtMillis = now - 6 * HOUR
        ),
        ShipmentEntity(
            awbNumber = "CP-SRT-6624",
            customerName = "Surat Textile Mills",
            customerPhone = "+91 98251 30411",
            originCity = "Surat (Ring Road)",
            destinationCity = "Ahmedabad (Narol)",
            cargoDescription = "36 Bales • Dyed Cotton Fabric",
            weightKg = 910.0,
            packagesCount = 36,
            freightAmountInr = 21400.0,
            paymentMode = "To-Pay",
            status = ShipmentStatus.BOOKED,
            vehicleOrDriver = "GJ-05-BT-4419 • Bhavesh Patel",
            createdAtMillis = now - 10 * HOUR
        ),
        ShipmentEntity(
            awbNumber = "CP-HYD-5918",
            customerName = "Zest Pharma Distributors",
            customerPhone = "+91 99490 66215",
            originCity = "Hyderabad (Jeedimetla)",
            destinationCity = "Chennai (Guindy)",
            cargoDescription = "18 Insulated Boxes • Medical Supplies",
            weightKg = 265.0,
            packagesCount = 18,
            freightAmountInr = 19200.0,
            paymentMode = "Paid",
            status = ShipmentStatus.DELIVERED,
            vehicleOrDriver = "TS-07-UJ-5520 • Karthik Rao",
            createdAtMillis = now - 1 * DAY
        ),
        ShipmentEntity(
            awbNumber = "CP-BLR-5204",
            customerName = "Kochi Spice Exports",
            customerPhone = "+91 94471 89022",
            originCity = "Kochi (Willingdon)",
            destinationCity = "Mumbai (JNPT)",
            cargoDescription = "40 Gunny Sacks • Graded Black Pepper",
            weightKg = 1250.0,
            packagesCount = 40,
            freightAmountInr = 46500.0,
            paymentMode = "Credit",
            status = ShipmentStatus.IN_TRANSIT,
            vehicleOrDriver = "KL-07-CW-3109 • Arun Menon",
            createdAtMillis = now - 2 * DAY
        ),
        ShipmentEntity(
            awbNumber = "CP-JAI-4881",
            customerName = "Jaipur Craft Emporium",
            customerPhone = "+91 98290 14780",
            originCity = "Jaipur (Sitapura)",
            destinationCity = "Kolkata (Howrah)",
            cargoDescription = "15 Pallets • Ceramic Decor & Brassware",
            weightKg = 540.0,
            packagesCount = 15,
            freightAmountInr = 29750.0,
            paymentMode = "Paid",
            status = ShipmentStatus.DELIVERED,
            vehicleOrDriver = "RJ-14-GH-7712 • Vikram Shekhawat",
            createdAtMillis = now - 3 * DAY
        )
    )

    fun sampleQuotations(now: Long = System.currentTimeMillis()): List<QuotationEntity> = listOf(
        QuotationEntity(
            quoteNumber = "QT-2026-106",
            clientName = "Tata Autocomp Systems",
            clientPhone = "+91 98230 44120",
            originCity = "Pune (Pimpri)",
            destinationCity = "Chennai (Sriperumbudur)",
            cargoType = "Palletized Auto Parts",
            weightKg = 1400.0,
            ratePerKgInr = 26.0,
            baseFreightInr = 36400.0,
            loadingChargesInr = 2200.0,
            docketChargesInr = 650.0,
            gstPercent = 12.0,
            totalAmountInr = 43960.0,
            validUntilLabel = "20 Dec 2026",
            notes = "Door pickup & tail-lift unloading included. Transit 48 hrs.",
            status = QuotationStatus.SENT,
            createdAtMillis = now - 3 * HOUR
        ),
        QuotationEntity(
            quoteNumber = "QT-2026-105",
            clientName = "Deccan Agro Foods",
            clientPhone = "+91 97654 22109",
            originCity = "Nashik (Ambad)",
            destinationCity = "Mumbai (APMC Vashi)",
            cargoType = "Express Box Cargo",
            weightKg = 850.0,
            ratePerKgInr = 14.0,
            baseFreightInr = 11900.0,
            loadingChargesInr = 950.0,
            docketChargesInr = 350.0,
            gstPercent = 5.0,
            totalAmountInr = 13860.0,
            validUntilLabel = "18 Dec 2026",
            notes = "Early morning slot delivery before 7:00 AM.",
            status = QuotationStatus.APPROVED,
            createdAtMillis = now - 8 * HOUR
        ),
        QuotationEntity(
            quoteNumber = "QT-2026-104",
            clientName = "Lakshmi Precision Tools",
            clientPhone = "+91 98422 77014",
            originCity = "Coimbatore (SIDCO)",
            destinationCity = "Bengaluru (Bommasandra)",
            cargoType = "Machinery Crates",
            weightKg = 620.0,
            ratePerKgInr = 22.0,
            baseFreightInr = 13640.0,
            loadingChargesInr = 1500.0,
            docketChargesInr = 500.0,
            gstPercent = 18.0,
            totalAmountInr = 18455.0,
            validUntilLabel = "22 Dec 2026",
            notes = "Forklift handling at origin included. Insurance extra at 0.2%.",
            status = QuotationStatus.DRAFT,
            createdAtMillis = now - 1 * DAY
        ),
        QuotationEntity(
            quoteNumber = "QT-2026-103",
            clientName = "Apex MedTech India",
            clientPhone = "+91 98103 55891",
            originCity = "Gurugram (Manesar)",
            destinationCity = "Chandigarh (Phase II)",
            cargoType = "Fragile Diagnostic Kits",
            weightKg = 310.0,
            ratePerKgInr = 28.0,
            baseFreightInr = 8680.0,
            loadingChargesInr = 700.0,
            docketChargesInr = 400.0,
            gstPercent = 12.0,
            totalAmountInr = 10954.0,
            validUntilLabel = "16 Dec 2026",
            notes = "Dedicated closed-body container van. POD within 24 hrs.",
            status = QuotationStatus.APPROVED,
            createdAtMillis = now - 2 * DAY
        ),
        QuotationEntity(
            quoteNumber = "QT-2026-102",
            clientName = "Sagar Marine Cables",
            clientPhone = "+91 98210 99345",
            originCity = "Vadodara (Makarpura)",
            destinationCity = "Visakhapatnam",
            cargoType = "Heavy Cable Drums",
            weightKg = 2200.0,
            ratePerKgInr = 24.0,
            baseFreightInr = 52800.0,
            loadingChargesInr = 3500.0,
            docketChargesInr = 750.0,
            gstPercent = 18.0,
            totalAmountInr = 67319.0,
            validUntilLabel = "25 Dec 2026",
            notes = "14ft Eicher part-load space reserved; tarpaulin double cover.",
            status = QuotationStatus.SENT,
            createdAtMillis = now - 3 * DAY
        ),
        QuotationEntity(
            quoteNumber = "QT-2026-101",
            clientName = "Nanda Footwears Pvt Ltd",
            clientPhone = "+91 97170 61204",
            originCity = "Agra (Sikandra)",
            destinationCity = "Lucknow (Transport Nagar)",
            cargoType = "Carton Footwear Lots",
            weightKg = 480.0,
            ratePerKgInr = 16.0,
            baseFreightInr = 7680.0,
            loadingChargesInr = 600.0,
            docketChargesInr = 300.0,
            gstPercent = 12.0,
            totalAmountInr = 9610.0,
            validUntilLabel = "14 Dec 2026",
            notes = "Overnight express linehaul departure at 10:30 PM.",
            status = QuotationStatus.APPROVED,
            createdAtMillis = now - 4 * DAY
        )
    )

    fun sampleInvoices(now: Long = System.currentTimeMillis()): List<InvoiceEntity> = listOf(
        InvoiceEntity(
            invoiceNumber = "INV-2627-046",
            shipmentAwb = "CP-MUM-8492",
            clientName = "Reliance Retail Hub",
            clientGstin = "27AABCR1718E1Z9",
            originToDest = "Mumbai → Pune",
            subtotalInr = 14800.0,
            gstPercent = 12.0,
            gstAmountInr = 1776.0,
            totalInr = 16576.0,
            paidInr = 0.0,
            paymentStatus = InvoiceStatus.PENDING,
            dueDateLabel = "13 Dec 2026",
            createdAtMillis = now - 2 * HOUR
        ),
        InvoiceEntity(
            invoiceNumber = "INV-2627-045",
            shipmentAwb = "CP-DEL-7310",
            clientName = "Bharat Electronics Ltd",
            clientGstin = "29AAACB5982K1Z4",
            originToDest = "Delhi → Bengaluru",
            subtotalInr = 38500.0,
            gstPercent = 18.0,
            gstAmountInr = 6930.0,
            totalInr = 45430.0,
            paidInr = 45430.0,
            paymentStatus = InvoiceStatus.PAID,
            dueDateLabel = "08 Dec 2026",
            createdAtMillis = now - 5 * HOUR
        ),
        InvoiceEntity(
            invoiceNumber = "INV-2627-044",
            shipmentAwb = "CP-BLR-5204",
            clientName = "Kochi Spice Exports",
            clientGstin = "32AADCK4021M1Z7",
            originToDest = "Kochi → Mumbai",
            subtotalInr = 46500.0,
            gstPercent = 5.0,
            gstAmountInr = 2325.0,
            totalInr = 48825.0,
            paidInr = 25000.0,
            paymentStatus = InvoiceStatus.PARTIAL,
            dueDateLabel = "10 Dec 2026",
            createdAtMillis = now - 1 * DAY
        ),
        InvoiceEntity(
            invoiceNumber = "INV-2627-043",
            shipmentAwb = "CP-HYD-5918",
            clientName = "Zest Pharma Distributors",
            clientGstin = "36AAACZ8841P1Z2",
            originToDest = "Hyderabad → Chennai",
            subtotalInr = 19200.0,
            gstPercent = 12.0,
            gstAmountInr = 2304.0,
            totalInr = 21504.0,
            paidInr = 21504.0,
            paymentStatus = InvoiceStatus.PAID,
            dueDateLabel = "06 Dec 2026",
            createdAtMillis = now - 2 * DAY
        ),
        InvoiceEntity(
            invoiceNumber = "INV-2627-042",
            shipmentAwb = "CP-SRT-6624",
            clientName = "Surat Textile Mills",
            clientGstin = "24AABCS2910L1Z8",
            originToDest = "Surat → Ahmedabad",
            subtotalInr = 21400.0,
            gstPercent = 5.0,
            gstAmountInr = 1070.0,
            totalInr = 22470.0,
            paidInr = 0.0,
            paymentStatus = InvoiceStatus.OVERDUE,
            dueDateLabel = "02 Dec 2026",
            createdAtMillis = now - 4 * DAY
        ),
        InvoiceEntity(
            invoiceNumber = "INV-2627-041",
            shipmentAwb = "CP-JAI-4881",
            clientName = "Jaipur Craft Emporium",
            clientGstin = "08AAECJ6109R1Z1",
            originToDest = "Jaipur → Kolkata",
            subtotalInr = 29750.0,
            gstPercent = 12.0,
            gstAmountInr = 3570.0,
            totalInr = 33320.0,
            paidInr = 33320.0,
            paymentStatus = InvoiceStatus.PAID,
            dueDateLabel = "05 Dec 2026",
            createdAtMillis = now - 5 * DAY
        )
    )

    fun samplePorterExpenses(now: Long = System.currentTimeMillis()): List<PorterExpenseEntity> = listOf(
        PorterExpenseEntity(
            voucherNumber = "PE-406",
            porterName = "Ramesh Yadav",
            porterPhone = "+91 98214 11203",
            shipmentAwb = "CP-MUM-8492",
            taskType = "Loading",
            hubLocation = "Bhiwandi Hub Bay 4",
            weightHandledKg = 420.0,
            amountInr = 850.0,
            paymentMode = "UPI",
            isSettled = true,
            createdAtMillis = now - 1 * HOUR
        ),
        PorterExpenseEntity(
            voucherNumber = "PE-405",
            porterName = "Suresh Kumar",
            porterPhone = "+91 98182 44091",
            shipmentAwb = "CP-DEL-7310",
            taskType = "Crate Strapping & Loading",
            hubLocation = "Okhla Phase III Dock",
            weightHandledKg = 680.0,
            amountInr = 1400.0,
            paymentMode = "Cash",
            isSettled = false,
            createdAtMillis = now - 4 * HOUR
        ),
        PorterExpenseEntity(
            voucherNumber = "PE-404",
            porterName = "Mahesh Pawar",
            porterPhone = "+91 97661 88320",
            shipmentAwb = "CP-SRT-6624",
            taskType = "Warehouse Shifting",
            hubLocation = "Surat Ring Road Godown",
            weightHandledKg = 910.0,
            amountInr = 1650.0,
            paymentMode = "Cash",
            isSettled = false,
            createdAtMillis = now - 9 * HOUR
        ),
        PorterExpenseEntity(
            voucherNumber = "PE-403",
            porterName = "Vikram Singh",
            porterPhone = "+91 98860 32149",
            shipmentAwb = "CP-BLR-5204",
            taskType = "Last-Mile Cartage",
            hubLocation = "Willingdon Island Berth 2",
            weightHandledKg = 1250.0,
            amountInr = 2100.0,
            paymentMode = "UPI",
            isSettled = true,
            createdAtMillis = now - 1 * DAY
        ),
        PorterExpenseEntity(
            voucherNumber = "PE-402",
            porterName = "Arjun Nair",
            porterPhone = "+91 94440 77812",
            shipmentAwb = "CP-HYD-5918",
            taskType = "Unloading",
            hubLocation = "Guindy Industrial Estate",
            weightHandledKg = 265.0,
            amountInr = 650.0,
            paymentMode = "UPI",
            isSettled = true,
            createdAtMillis = now - 2 * DAY
        ),
        PorterExpenseEntity(
            voucherNumber = "PE-401",
            porterName = "Deepak Verma",
            porterPhone = "+91 98311 50940",
            shipmentAwb = "CP-JAI-4881",
            taskType = "Pallet Unloading",
            hubLocation = "Howrah Freight Terminal",
            weightHandledKg = 540.0,
            amountInr = 1150.0,
            paymentMode = "Cash",
            isSettled = true,
            createdAtMillis = now - 3 * DAY
        )
    )
}
