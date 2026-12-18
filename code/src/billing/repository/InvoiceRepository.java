package billing.repository;

import billing.model.Invoice;
import java.util.List;

 //Repository pattern
// el service btet3amel ma3a el interface da bas, fa nenqdar nbaddel el file b database men gher ma n8ayar el service
public interface InvoiceRepository {
   
    List<Invoice> loadAll();

    void saveAll(List<Invoice> invoices);
}
