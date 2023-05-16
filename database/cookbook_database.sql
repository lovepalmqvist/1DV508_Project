drop schema cookbook;
CREATE SCHEMA cookbook;
use cookbook;
create table Users (
    UserID      int auto_increment,
	userName    varchar(20) not null,
    name 		varchar(40) not null,
    Password	varchar(40) not null,
    isAdmin 	Boolean,
    primary key(UserID)
);

create table Recipies (
	RecID 		int auto_increment,
    description TEXT,
    category 	varchar(20),
    name 	varchar(20),
    shortdescription TEXT,
    primary key(RecID)
);

create table Ingredients (
    IngID     int auto_increment,
    name     varchar(20),
    primary key(IngID)
);

create table RecipeMeasures (
    RecID     int,
    IngID     int,
    Amount     int,
    Unit     varchar(10),
    foreign key(RecID) references Recipies(RecID),
    foreign key(IngID) references Ingredients(IngID)
);

create table Tags (
	TagID int not null AUTO_INCREMENT,
    TagName varchar(50) not null,
    primary key(TagID)
    );

create table RecipeTags (
	RecID 	int,
    TagID	int,
    foreign key (RecID) references Recipies (RecID),
    foreign key (TagID) references Tags (TagID)
);

create table Favorites (
	UserID 	int,
    RecID 	int,
    foreign key (RecID) references Recipies (RecID),
    foreign key (UserID) references Users (UserID)
);

create table Ratings_comments (
	UserID 	int,
    RecID 	int,
    Rating 	int, 
    Comment TEXT,
    foreign key (RecID) references Recipies (RecID),
    foreign key (UserID) references Users (UserID)
);

create table ShoppingList ( 
	ListID 	int,
    RecID	int,
    Amount 	int,
    foreign key (RecID) references Recipies (RecID)
);

create table Notification (
	RecID 	int,
    UserID 	int,
    message TEXT,
    foreign key (UserID) references Users (UserID),
    foreign key (RecID) references Recipies (RecID)
);

# This means you can only have ONE recipe for every day.
# What if you add something to Monday when you have already written things for Tuesday and Wednesday? New Table: Week
create table Lists (
	ListID 	int auto_increment,
    UserID 	int,
    Date TIMESTAMP default CURRENT_TIMESTAMP,
    primary key(ListID)
);

CREATE TABLE Week (
    currentDate DATE,
    ListID INT,
    RecID INT,
    PRIMARY KEY (currentDate, ListID, RecID),
    FOREIGN KEY (ListID) REFERENCES Lists(ListID),
    FOREIGN KEY (RecID) REFERENCES Recipies(RecID)
);


CREATE TABLE `cookbook`.`help` (
  `Help` VARCHAR(700) NOT NULL,
  PRIMARY KEY (`Help`));
