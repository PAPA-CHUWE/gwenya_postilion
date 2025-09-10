package com.nmbz.gwenyaplus.Enums;

import lombok.Getter;


@Getter
public enum ProductCategory {
    ELECTRONICS("Electronics", "Items such as smartphones, laptops, cameras, and other electronic gadgets."),
    APPAREL_FASHION("Apparel and Fashion", "Clothing, shoes, accessories, and fashion-related items."),
    HOME_KITCHEN_APPLIANCES("Home and Kitchen Appliances", "Products like refrigerators, microwaves, blenders, and other household appliances."),
    BEAUTY_PERSONAL_CARE("Beauty and Personal Care", "Skincare products, makeup, hair care, and grooming essentials."),
    FURNITURE_HOME_DECOR("Furniture and Home Decor", "Furniture items, home decor, and furnishings for interior design purposes."),
    SPORTS_OUTDOORS("Sports and Outdoors", "Products related to sports equipment, outdoor gear, and recreational activities."),
    BOOKS_MEDIA("Books and Media", "Books, e-books, movies, music, and other forms of entertainment media."),
    TOYS_GAMES("Toys and Games", "Children's toys, board games, video games, and other recreational items for play."),
    AUTOMOTIVE("Automotive", "Products related to automobiles, such as car accessories, parts, and maintenance tools."),
    HEALTH_WELLNESS("Health and Wellness", "Vitamins, supplements, fitness equipment, and wellness-related items.");

    private final String category;
    private final String description;

    ProductCategory(String category, String description) {
        this.category = category;
        this.description = description;
    }

}
