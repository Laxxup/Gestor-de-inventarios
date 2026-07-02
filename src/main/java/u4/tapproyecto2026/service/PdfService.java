package u4.tapproyecto2026.service;

import com.itextpdf.kernel.pdf.*;
import com.itextpdf.layout.*;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.*;
import u4.tapproyecto2026.model.Producto;
import u4.tapproyecto2026.model.VentaTabla;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class PdfService {

    public void generarReporteProductos(List<Producto> productos) {

        String destino = generarNombreArchivo("Reporte_Productos");

        try {
            PdfWriter writer = new PdfWriter(destino);
            PdfDocument pdf = new PdfDocument(writer);
            Document doc = new Document(pdf);

            doc.add(new Paragraph("Reporte de Inventario")
                    .setBold().setFontSize(18));

            doc.add(new Paragraph("Fecha: " + LocalDate.now()));
            doc.add(new Paragraph("\n"));

            Table tabla = new Table(UnitValue.createPercentArray(new float[]{10, 30, 25, 15, 20}))
                    .useAllAvailableWidth();

            tabla.addHeaderCell("ID");
            tabla.addHeaderCell("Nombre");
            tabla.addHeaderCell("Categoría");
            tabla.addHeaderCell("Precio");
            tabla.addHeaderCell("Stock");

            for (Producto p : productos) {
                tabla.addCell(String.valueOf(p.getId()));
                tabla.addCell(p.getNombre());
                tabla.addCell(p.getCategoria());
                tabla.addCell("$" + p.getPrecio());
                tabla.addCell(String.valueOf(p.getStock()));
            }

            doc.add(tabla);
            doc.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void generarReporteVentas(List<VentaTabla> ventas) {

        String destino = generarNombreArchivo("Reporte_Ventas");

        try {
            PdfWriter writer = new PdfWriter(destino);
            PdfDocument pdf = new PdfDocument(writer);
            Document doc = new Document(pdf);

            doc.add(new Paragraph("Reporte de Ventas")
                    .setBold().setFontSize(18)
                    .setTextAlignment(TextAlignment.CENTER));

            doc.add(new Paragraph("Fecha: " + LocalDateTime.now()));
            doc.add(new Paragraph("\n"));

            float[] cols = {50f, 150f, 70f, 80f, 80f, 100f};
            Table tabla = new Table(cols);

            tabla.addCell("ID");
            tabla.addCell("Producto");
            tabla.addCell("Cantidad");
            tabla.addCell("Precio");
            tabla.addCell("Subtotal");
            tabla.addCell("Fecha");

            double total = 0;

            for (VentaTabla v : ventas) {
                tabla.addCell(String.valueOf(v.getIdVenta()));
                tabla.addCell(v.getNombreProducto());
                tabla.addCell(String.valueOf(v.getCantidad()));
                tabla.addCell("$" + v.getPrecioUnitario());
                tabla.addCell("$" + v.getSubtotal());
                tabla.addCell(v.getFecha());

                total += v.getSubtotal();
            }

            doc.add(tabla);

            doc.add(new Paragraph("\nTOTAL: $" + total)
                    .setBold()
                    .setTextAlignment(TextAlignment.RIGHT));

            doc.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String generarNombreArchivo(String prefijo) {

        java.time.LocalDateTime ahora = java.time.LocalDateTime.now();

        java.time.format.DateTimeFormatter formatter =
                java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

        return prefijo + "_" + ahora.format(formatter) + ".pdf";
    }
}