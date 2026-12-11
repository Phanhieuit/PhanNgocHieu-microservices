-- Run in SSMS on the SAME server/instance used in SQLSERVER_URL.
USE master;
GO
IF DB_ID(N'lab02_order_db') IS NULL
    CREATE DATABASE lab02_order_db;
GO
-- JPA creates orders, order_items, carts and cart_items on startup.
