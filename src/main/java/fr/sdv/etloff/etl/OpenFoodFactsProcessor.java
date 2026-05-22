package fr.sdv.etloff.etl;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import fr.sdv.etloff.domain.Produit;
import fr.sdv.etloff.parser.CsvLineParser;
import fr.sdv.etloff.service.ProduitMapper;

@Component
public class OpenFoodFactsProcessor implements ItemProcessor<String, Produit> {

    private final ProduitMapper produitMapper;

    public OpenFoodFactsProcessor(ProduitMapper produitMapper) {
        this.produitMapper = produitMapper;
    }

    @Override
    public Produit process(String line) {
        CsvProductRecord record = CsvLineParser.parseLine(line);
        if (record == null) {
            return null;
        }
        return produitMapper.toEntity(record);
    }
}
