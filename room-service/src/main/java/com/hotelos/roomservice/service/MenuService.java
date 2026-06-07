package com.hotelos.roomservice.service;

import com.hotelos.roomservice.model.MenuItem;
import com.hotelos.roomservice.repository.MenuItemRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class MenuService {

    private final MenuItemRepository menuRepository;

    public MenuService(MenuItemRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @PostConstruct
    public void initMenu() {
        if (menuRepository.count() == 0) {
            menuRepository.saveAll(Arrays.asList(
                    new MenuItem(null, "Hot Coffee", 4.50, "BEVERAGE"),
                    new MenuItem(null, "Club Sandwich", 7.00, "SNACK"),
                    new MenuItem(null, "Beef Steak Combo", 25.00, "MAIN"),
                    new MenuItem(null, "Orange Juice", 3.50, "BEVERAGE"),
                    new MenuItem(null, "Chocolate Cake", 6.00, "SNACK")
            ));
        }
    }

    public List<MenuItem> getMenu() {
        return menuRepository.findAll();
    }
}
