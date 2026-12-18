package billing.repository;

import billing.model.Invoice;
import billing.model.InvoiceItem;
import billing.model.Payment;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FileInvoiceRepository implements InvoiceRepository {
    public static class StorageException extends RuntimeException {
        public StorageException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    private final Path file;

    public FileInvoiceRepository(Path file) {
        this.file = file;
    }

    @Override
    // bne2ra el file satr satr: I = invoice, T = band, P = daf3a
    public List<Invoice> loadAll() {
        List<Invoice> result = new ArrayList<>();
        if (!Files.exists(file)) return result;
        try {
            Invoice current = null;
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.trim().isEmpty()) continue;
                String[] f = line.split("\\|", -1);
                switch (f[0]) {
                    case "I":
                        current = new Invoice(f[1], f[2], f[3], LocalDate.parse(f[4]));
                        current.setDiscount(Double.parseDouble(f[5]), Double.parseDouble(f[6]));
                        result.add(current);
                        break;
                    case "T":
                        current.addItem(new InvoiceItem(f[1], Integer.parseInt(f[2]), Double.parseDouble(f[3])));
                        break;
                    case "P":
                        current.addPayment(new Payment(LocalDateTime.parse(f[1]), Double.parseDouble(f[2]), f[3]));
                        break;
                    default:
                        throw new IllegalArgumentException("Unknown record: " + f[0]);
                }
            }
            return result;
        } catch (IOException | RuntimeException e) {
            
            throw new StorageException("Could not read the invoices file (" + file + "). "
                    + "The file may be missing permissions or damaged.", e);
        }
    }

    @Override
    // bnektob fe file mo2aqat (.tmp) el awel w ba3dein benbaddel beh el asli, 3ashan law 7asal error fel nos el file el asli mayetkharbesh
    public void saveAll(List<Invoice> invoices) {
        StringBuilder sb = new StringBuilder();
        for (Invoice inv : invoices) {
            sb.append("I|").append(inv.getId()).append('|').append(inv.getPatientId()).append('|')
              .append(clean(inv.getPatientName())).append('|').append(inv.getDate()).append('|')
              .append(inv.getDiscountPercent()).append('|').append(inv.getDiscountFixed()).append('\n');
            for (InvoiceItem it : inv.getItems()) {
                sb.append("T|").append(clean(it.getDescription())).append('|')
                  .append(it.getQuantity()).append('|').append(it.getUnitPrice()).append('\n');
            }
            for (Payment p : inv.getPayments()) {
                sb.append("P|").append(p.getTime()).append('|').append(p.getAmount()).append('|')
                  .append(clean(p.getMethod())).append('\n');
            }
        }
        try {
            Path dir = file.toAbsolutePath().getParent();
            if (dir != null) Files.createDirectories(dir);
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.write(tmp, sb.toString().getBytes(StandardCharsets.UTF_8));
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new StorageException("Could not save the invoices file (" + file + ").", e);
        }
    }

    // bnshel el | w el satr el gedid men el naas 3ashan matekassarsh format el file
    private String clean(String text) {
        return text.replace('|', '/').replace('\n', ' ').replace('\r', ' ');
    }
}
