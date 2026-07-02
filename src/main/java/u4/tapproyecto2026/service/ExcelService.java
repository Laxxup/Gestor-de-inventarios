package u4.tapproyecto2026.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import u4.tapproyecto2026.model.Producto;
import u4.tapproyecto2026.model.VentaTabla;

import java.io.FileOutputStream;
import java.util.List;

public class ExcelService {

    public void exportarProductos(List<Producto> productos) {
        String archivo = generarNombreArchivo("Reporte_Productos");

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Inventario");

            // Encabezados
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("ID");
            header.createCell(1).setCellValue("Nombre");
            header.createCell(2).setCellValue("Categoría");
            header.createCell(3).setCellValue("Precio");
            header.createCell(4).setCellValue("Stock");

            // Datos
            int fila = 1;
            for (Producto p : productos) {
                Row row = sheet.createRow(fila++);

                row.createCell(0).setCellValue(p.getId());
                row.createCell(1).setCellValue(p.getNombre());
                row.createCell(2).setCellValue(p.getCategoria());
                row.createCell(3).setCellValue(p.getPrecio());
                row.createCell(4).setCellValue(p.getStock());
            }

            // Auto-ajuste
            for (int i = 0; i < 5; i++) {
                sheet.autoSizeColumn(i);
            }

            FileOutputStream fos = new FileOutputStream(archivo);
            workbook.write(fos);
            fos.close();

            System.out.println("Excel de productos generado.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void exportarVentas(List<VentaTabla> ventas) {
        String archivo = "Reporte_Ventas.xlsx";

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Ventas");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("ID Venta");
            header.createCell(1).setCellValue("Producto");
            header.createCell(2).setCellValue("Cantidad");
            header.createCell(3).setCellValue("Precio");
            header.createCell(4).setCellValue("Subtotal");
            header.createCell(5).setCellValue("Fecha");

            int fila = 1;
            for (VentaTabla v : ventas) {
                Row row = sheet.createRow(fila++);

                row.createCell(0).setCellValue(v.getIdVenta());
                row.createCell(1).setCellValue(v.getNombreProducto());
                row.createCell(2).setCellValue(v.getCantidad());
                row.createCell(3).setCellValue(v.getPrecioUnitario());
                row.createCell(4).setCellValue(v.getSubtotal());
                row.createCell(5).setCellValue(v.getFecha());
            }

            for (int i = 0; i < 6; i++) {
                sheet.autoSizeColumn(i);
            }

            FileOutputStream fos = new FileOutputStream(archivo);
            workbook.write(fos);
            fos.close();

            System.out.println("Excel de ventas generado.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String generarNombreArchivo(String prefijo) {

        java.time.LocalDateTime ahora = java.time.LocalDateTime.now();

        java.time.format.DateTimeFormatter formatter =
                java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

        return prefijo + "_" + ahora.format(formatter) + ".xlsx";
    }
}