INSERT INTO Recipies (description, category, name, shortdescription) VALUES 
('A delicious vegetarian burger made with black beans and spices, served on a toasted bun with avocado, lettuce, and tomato.', 'fast veggy', 'Vegetarian Burger', 'A tasty and healthy alternative to traditional burgers.');

INSERT INTO Tags (RecID, Tag) VALUES (1, 'fast food');
INSERT INTO Tags (RecID, Tag) VALUES (1, 'vegan');
INSERT INTO Tags (RecID, Tag) VALUES (1, 'burger');

INSERT INTO Recipies (description, category, name, shortdescription) VALUES 
('A classic Italian dish made with pasta, ground beef, and tomato sauce.', 'pasta', 'Spaghetti Bolognese', 'A hearty and comforting meal that is perfect for cold nights.');

INSERT INTO Tags (RecID, Tag) VALUES (2, 'pasta');
INSERT INTO Tags (RecID, Tag) VALUES (2, 'comfy food');
INSERT INTO Tags (RecID, Tag) VALUES (2, 'meat');

INSERT INTO Users (userName, name, Password, isAdmin)
VALUES ('user', 'John Johnsson', 'password', false);

INSERT INTO Lists (UserID) VALUES (1);
INSERT INTO Lists (UserID) VALUES (1);

INSERT INTO Week (currentDate, ListID, RecID) VALUES 
('2023-05-01', 1, 1),
('2023-05-02', 1, 1),
('2023-05-03', 1, 1),
('2023-05-04', 1, 1),
('2023-05-05', 1, 2),
('2023-05-06', 1, 2),
('2023-05-07', 1, 2);

INSERT INTO Recipies (description, category, name, shortdescription) VALUES 
('A healthy and refreshing salad made with fresh greens, grilled chicken.', 'salad', 'Chicken salad', 'A satisfying and nutritious meal that is perfect for summer.');

INSERT INTO Tags (RecID, Tag) VALUES (3, 'salad');
INSERT INTO Tags (RecID, Tag) VALUES (3, 'healthy');
INSERT INTO Tags (RecID, Tag) VALUES (3, 'chicken');

INSERT INTO ShoppingList (ListID, RecID, Amount) VALUES 
(1, 1, 2),
(1, 3, 1);

INSERT INTO Favorites (UserID, RecID) VALUES
(1, 1),
(1, 2)







// ALTERNATIV


use cookbook;


INSERT INTO Tags (TagName) VALUES ('Vegetarian');
INSERT INTO Tags (TagName) VALUES ('Vegan');
INSERT INTO Tags (TagName) VALUES ('Lactose free');
INSERT INTO Tags (TagName) VALUES ('Gluten free');
INSERT INTO Tags (TagName) VALUES ('Starter');
INSERT INTO Tags (TagName) VALUES ('Main course');
INSERT INTO Tags (TagName) VALUES ('Dessert');
INSERT INTO Tags (TagName) VALUES ('Sweets');


INSERT INTO Recipies (description, name, shortdescription)
VALUES ('This is a delicious spaghetti recipe with homemade tomato sauce and meatballs', 'Spaghetti and Meatballs', 'Homemade tomato sauce and meatballs served with spaghetti noodles');

INSERT INTO Ingredients (name, Unit) VALUES ('ground beef', 'lb');
INSERT INTO Ingredients (name, Unit) VALUES ('spaghetti noodles', 'oz');
INSERT INTO Ingredients (name, Unit) VALUES ('tomato sauce', 'can');
INSERT INTO Ingredients (name, Unit) VALUES ('breadcrumbs', 'cup');
INSERT INTO Ingredients (name, Unit) VALUES ('onion', '');
INSERT INTO Ingredients (name, Unit) VALUES ('garlic', 'cloves');
INSERT INTO Ingredients (name, Unit) VALUES ('parmesan cheese', 'tbsp');

INSERT INTO RecipeMeasures (RecID, IngID, Amount) VALUES (1, 1, 1);
INSERT INTO RecipeMeasures (RecID, IngID, Amount) VALUES (1, 2, 16);
INSERT INTO RecipeMeasures (RecID, IngID, Amount) VALUES (1, 3, 1);
INSERT INTO RecipeMeasures (RecID, IngID, Amount) VALUES (1, 4, 0.5);
INSERT INTO RecipeMeasures (RecID, IngID, Amount) VALUES (1, 5, 1);
INSERT INTO RecipeMeasures (RecID, IngID, Amount) VALUES (1, 6, 2);
INSERT INTO RecipeMeasures (RecID, IngID, Amount) VALUES (1, 7, 0.25);

INSERT INTO RecipeTags (RecID, TagID) VALUES (1, 3);
INSERT INTO RecipeTags (RecID, TagID) VALUES (1, 6);


INSERT INTO Recipies (description, name, shortdescription)
VALUES ('Salad with quinoa, grilled chicken, and mixed vegetables', 'Grilled Chicken and Quinoa Salad', 'A healthy salad with quinoa, chicken, and mixed veggies');

INSERT INTO Ingredients (name, Unit) VALUES ('quinoa', 'cup');
INSERT INTO Ingredients (name, Unit) VALUES ('chicken breast', '');
INSERT INTO Ingredients (name, Unit) VALUES ('mixed vegetables', 'cup');
INSERT INTO Ingredients (name, Unit) VALUES ('olive oil', 'tbsp');
INSERT INTO Ingredients (name, Unit) VALUES ('lemon juice', 'tbsp');
INSERT INTO Ingredients (name, Unit) VALUES ('honey', 'tsp');

INSERT INTO RecipeMeasures (RecID, IngID, Amount) VALUES (2, 8, 1);
INSERT INTO RecipeMeasures (RecID, IngID, Amount) VALUES (2, 9, 1);
INSERT INTO RecipeMeasures (RecID, IngID, Amount) VALUES (2, 10, 2);
INSERT INTO RecipeMeasures (RecID, IngID, Amount) VALUES (2, 11, 1);
INSERT INTO RecipeMeasures (RecID, IngID, Amount) VALUES (2, 12, 1);
INSERT INTO RecipeMeasures (RecID, IngID, Amount) VALUES (2, 13, 0.5);

INSERT INTO RecipeTags (RecID, TagID) VALUES (2, 3);
INSERT INTO RecipeTags (RecID, TagID) VALUES (2, 6);




