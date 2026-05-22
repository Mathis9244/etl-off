package fr.sdv.etloff.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.sdv.etloff.api.dto.ElementCountDto;
import fr.sdv.etloff.api.dto.ProduitDto;
import fr.sdv.etloff.dao.AdditifDao;
import fr.sdv.etloff.dao.AllergeneDao;
import fr.sdv.etloff.dao.IngredientDao;
import fr.sdv.etloff.dao.ProduitDao;
import fr.sdv.etloff.domain.Produit;

@Service
@Transactional(readOnly = true)
public class ProductAnalyticsService {

    private final ProduitDao produitDao;
    private final IngredientDao ingredientDao;
    private final AllergeneDao allergeneDao;
    private final AdditifDao additifDao;

    public ProductAnalyticsService(
            ProduitDao produitDao,
            IngredientDao ingredientDao,
            AllergeneDao allergeneDao,
            AdditifDao additifDao) {
        this.produitDao = produitDao;
        this.ingredientDao = ingredientDao;
        this.allergeneDao = allergeneDao;
        this.additifDao = additifDao;
    }

    public List<ProduitDto> topByBrand(String brand, int limit) {
        ensureBrandExists(brand);
        return produitDao.findTopByBrand(brand, limit).stream().map(ProduitDto::from).toList();
    }

    public List<ProduitDto> topByCategory(String category, int limit) {
        ensureCategoryExists(category);
        return produitDao.findTopByCategory(category, limit).stream().map(ProduitDto::from).toList();
    }

    public List<ProduitDto> topByBrandAndCategory(String brand, String category, int limit) {
        ensureBrandExists(brand);
        ensureCategoryExists(category);
        return produitDao.findTopByBrandAndCategory(brand, category, limit).stream()
                .map(ProduitDto::from)
                .toList();
    }

    public List<ElementCountDto> topIngredients(int limit) {
        return mapCounts(ingredientDao.findTopByUsage(limit));
    }

    public List<ElementCountDto> topAllergens(int limit) {
        return mapCounts(allergeneDao.findTopByUsage(limit));
    }

    public List<ElementCountDto> topAdditives(int limit) {
        return mapCounts(additifDao.findTopByUsage(limit));
    }

    private void ensureBrandExists(String brand) {
        if (produitDao.countByBrandName(brand) == 0) {
            throw new ResourceNotFoundException("Marque introuvable : " + brand);
        }
    }

    private void ensureCategoryExists(String category) {
        if (produitDao.countByCategoryName(category) == 0) {
            throw new ResourceNotFoundException("Catégorie introuvable : " + category);
        }
    }

    private List<ElementCountDto> mapCounts(List<Object[]> rows) {
        return rows.stream()
                .map(row -> new ElementCountDto((String) row[0], ((Number) row[1]).longValue()))
                .toList();
    }
}
