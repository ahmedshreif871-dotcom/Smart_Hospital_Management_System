package billing.repository;

import billing.model.Invoice;
import java.util.List;

 //Repository pattern
public interface InvoiceRepository {
   
    List<Invoice> loadAll();

    void saveAll(List<Invoice> invoices);
}
