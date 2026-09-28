package edu.utsa.cs3773.shoppingwebappteam9.service;

import edu.utsa.cs3773.shoppingwebappteam9.domain.Product;
import edu.utsa.cs3773.shoppingwebappteam9.domain.ProductColor;
import edu.utsa.cs3773.shoppingwebappteam9.domain.ProductImage;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Seller;
import edu.utsa.cs3773.shoppingwebappteam9.repository.ProductRepository;
import edu.utsa.cs3773.shoppingwebappteam9.web.dto.ProductForm;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final FileStorageService fileStorageService;

    public ProductService(ProductRepository productRepository, FileStorageService fileStorageService) {
        this.productRepository = productRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public Product createListing(ProductForm form, Seller seller) throws IOException {
        Product product = new Product();
        product.setTitle(form.getTitle().trim());
        product.setDescription(form.getDescription());
        product.setPrice(form.getPrice());
        product.setStock(form.getStock());
        product.setSeller(seller);

        if (form.getColors() != null) {
            for (String colorName : form.getColors()) {
                if (colorName != null && !colorName.isBlank()) {
                    ProductColor color = new ProductColor();
                    color.setName(colorName.trim());
                    product.addColor(color);
                }
            }
        }

        if (form.getImages() != null) {
            int sortOrder = 0;
            for (MultipartFile file : form.getImages()) {
                if (file != null && !file.isEmpty()) {
                    String storedFilename = fileStorageService.store(file);
                    ProductImage image = new ProductImage();
                    image.setFilePath(storedFilename);
                    image.setSortOrder(sortOrder++);
                    product.addImage(image);
                }
            }
        }

        return productRepository.save(product);
    }

    public List<Product> findAllNewestFirst() {
        return productRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Product> findForSeller(Seller seller) {
        return productRepository.findBySellerOrderByCreatedAtDesc(seller);
    }

    @Transactional(readOnly = true)
    public Optional<Product> findById(Long id) {
        Optional<Product> product = productRepository.findById(id);
        // open-in-view is off: load both collections the detail page renders before the session closes.
        // (Fetching two List collections in one query would throw MultipleBagFetchException.)
        product.ifPresent(p -> {
            Hibernate.initialize(p.getImages());
            Hibernate.initialize(p.getColors());
        });
        return product;
    }

}
