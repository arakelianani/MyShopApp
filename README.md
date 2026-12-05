# E-commerce Android App

An Android e-commerce application that allows users to browse products, explore different categories, manage their shopping cart, place orders, view their order history, see total price of orders, add address.

## Features

- **User Authentication:** User registration and login.
- **Product Categories:** Browse products organized into different categories.
- **Product Browsing:** Explore available products and view product details.
- **Shopping Cart:** Add products to the cart and manage selected items.
- **Order Placement:** Place orders for selected products.
- **Order History:** View previously placed orders.

## Technologies Used

- Kotlin
- Jetpack Compose
- Firebase Authentication
- Firebase Firestore
- MVVM Architecture
- Android Studio

## Architecture

The application follows the **Model-View-ViewModel (MVVM)** architectural pattern to separate UI components from business logic and data management.

- **Model:** Represents application data and handles data operations.
- **View:** Built with Jetpack Compose to display the user interface.
- **ViewModel:** Manages UI-related data and communicates with the data layer.

Firebase Authentication is used for user authentication, while Cloud Firestore handles storing and retrieving application data, including products, categories, and orders.

## Purpose

This project was developed to strengthen Android development skills, practice MVVM architecture, integrate Firebase services, and build a complete e-commerce application using Kotlin and Jetpack Compose.
