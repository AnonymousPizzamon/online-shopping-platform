package edu.utsa.cs3773.shoppingwebappteam9.admin;

import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemRepository;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemService;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * My Listings: the admin's own create/edit screen for catalog items, with
 * photo uploads and custom fields. Writes the same {@link Item} rows the home
 * page, cart and checkout read, so a listing is immediately for sale.
 */
@Service
public class ListingService {

    /** Shown for an item with no uploaded photos (lives in static/images/). */
    static final String PLACEHOLDER_IMAGE = "product-placeholder.svg";

    private final ItemRepository itemRepository;
    private final ItemService itemService;
    private final FileStorageService fileStorageService;
    private final EntityManager entityManager;

    public ListingService(ItemRepository itemRepository, ItemService itemService,
                          FileStorageService fileStorageService, EntityManager entityManager) {
        this.itemRepository = itemRepository;
        this.itemService = itemService;
        this.fileStorageService = fileStorageService;
        this.entityManager = entityManager;
    }

    /** Every item except deleted ones; hidden ones are included so the admin can bring them back. */
    @Transactional(readOnly = true)
    public List<Item> findAll() {
        return itemRepository.findAll(Sort.by("name")).stream()
                .filter(item -> !item.isArchived())
                .toList();
    }

    @Transactional(readOnly = true)
    public Item find(long id) {
        return itemService.getForAdministration(id);
    }

    @Transactional
    public Item create(ListingForm form) throws IOException {
        Item item = new Item();
        applyDetails(item, form);
        item.setPhotos(storeAll(form.getImages()), PLACEHOLDER_IMAGE);
        return itemService.save(item);
    }

    /**
     * Updates details and custom fields, drops photos ticked for removal, and adds new
     * photos after the remaining ones. The first photo left is the main image.
     */
    @Transactional
    public Item update(long id, ListingForm form) throws IOException {
        Item item = itemService.getForAdministration(id);
        applyDetails(item, form);

        List<String> removed = item.getPhotos().stream()
                .filter(form.getRemovePhotos()::contains)
                .toList();
        List<String> photos = new ArrayList<>(item.getPhotos());
        photos.removeAll(removed);
        photos.addAll(storeAll(form.getImages()));
        item.setPhotos(photos, PLACEHOLDER_IMAGE);

        // Delete the files only once the change is committed.
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                removed.forEach(photo -> fileStorageService.delete(photo.substring(UploadsConfig.IMAGE_PREFIX.length())));
            }
        });
        return itemService.save(item);
    }

    /** Hides (false) or re-shows (true) a listing. Hidden items stay in past orders. */
    @Transactional
    public Item setActive(long id, boolean active) {
        Item item = itemService.getForAdministration(id);
        item.setActive(active);
        return item;
    }

    /**
     * Deletes a deactivated listing. One that was never ordered is removed with
     * its photos; one that appears in past orders is archived instead, so those
     * orders can still show what was bought.
     *
     * @return true if the row was removed, false if it was archived
     * @throws IllegalStateException if the listing is still active
     */
    @Transactional
    public boolean delete(long id) {
        Item item = itemService.getForAdministration(id);
        if (item.isActive()) {
            throw new IllegalStateException("Deactivate \"" + item.getName() + "\" before deleting it.");
        }
        Long orderLines = entityManager.createQuery(
                        "select count(l) from OrderItem l where l.item.id = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult();
        if (orderLines > 0) {
            item.archive();
            return false;
        }
        List<String> photos = List.copyOf(item.getPhotos());
        itemRepository.delete(item);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                photos.forEach(photo -> fileStorageService.delete(photo.substring(UploadsConfig.IMAGE_PREFIX.length())));
            }
        });
        return true;
    }

    private static void applyDetails(Item item, ListingForm form) {
        item.setName(form.getName().trim());
        item.setDescription(form.getDescription().trim());
        item.setPrice(form.getPrice());
        item.setSalePrice(form.getSalePrice());
        item.setAvailableQuantity(form.getQuantity());
        item.setActive(form.isActive());
        item.setFields(form.cleanedFields());
    }

    /** Saves each non-empty upload and returns its Item image path ("uploads/{name}"). */
    private List<String> storeAll(List<MultipartFile> files) throws IOException {
        List<String> stored = new ArrayList<>();
        if (files != null) {
            for (MultipartFile file : files) {
                if (file != null && !file.isEmpty()) {
                    stored.add(UploadsConfig.IMAGE_PREFIX + fileStorageService.store(file));
                }
            }
        }
        return stored;
    }
}
