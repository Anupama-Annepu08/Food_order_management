package com.saveur.foodorder.service;

import com.saveur.foodorder.model.MenuItem;
import com.saveur.foodorder.repository.MenuItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MenuService {

    @Autowired private MenuItemRepository menuRepo;

    public List<MenuItem> getAllAvailable()           { return menuRepo.findByAvailableTrue(); }
    public List<MenuItem> getAll()                   { return menuRepo.findAllByOrderByCategoryAsc(); }
    public List<MenuItem> getByCategory(String cat)  { return menuRepo.findByCategoryAndAvailableTrue(cat); }
    public Optional<MenuItem> getById(Long id)       { return menuRepo.findById(id); }
    public MenuItem save(MenuItem item)               { return menuRepo.save(item); }
    public void delete(Long id)                      { menuRepo.deleteById(id); }

    public List<MenuItem> search(String query)       { return menuRepo.searchByName(query); }

    // FIX: Expose combined search+category method used by AdminController
    public List<MenuItem> searchByNameAndCategory(String query, String category) {
        return menuRepo.searchByNameAndCategory(query, category);
    }

    public MenuItem toggleAvailability(Long id) {
        MenuItem item = menuRepo.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Item not found: " + id));
        item.setAvailable(!item.isAvailable());
        return menuRepo.save(item);
    }
}
