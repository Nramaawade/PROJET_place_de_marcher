package sn.isep.marche;

import org.junit.jupiter.api.Test;
import sn.isep.marche.service.StockService;

import static org.junit.jupiter.api.Assertions.*;

class StockServiceTest {

    @Test
    void consulterStockDisponible() throws Exception {

        StockService service = new StockService();

        long offreId = 1;

        int stockPhysique = service.consulterStock(offreId);
        int stockReserve = service.consulterStockReserve(offreId);
        int stockDisponible = service.consulterStockDisponible(offreId);

        assertEquals(
                stockPhysique - stockReserve,
                stockDisponible
        );
    }

    @Test
    void quantiteNegativeDoitEtreRefusee() {

        StockService service = new StockService();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.ajouterStock(1, -5)
        );
    }
}