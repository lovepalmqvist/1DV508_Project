            /**
             * Can only add new :( 
             */

            
            // Button addTagButton = new Button("Add Tag");
            // recipeDetailsBox.getChildren().add(addTagButton);

            // addTagButton.setOnAction(event -> {
            //   TextInputDialog dialog = new TextInputDialog();
            //   dialog.setTitle("Add Tag");
            //   dialog.setHeaderText("Enter a new tag");
            //   dialog.setContentText("Tag name:");
            
            //   Optional<String> result = dialog.showAndWait();
            //   result.ifPresent(tag -> {
            //     // Add the new tag to the recipe
            //     try {
            //       PreparedStatement addTagStmt = conn.prepareStatement(
            //           "INSERT INTO RecipeTags (RecID, TagID) VALUES (?, ?)");
            //       addTagStmt.setInt(1, id);
            
            //       // Check if the tag already exists in the Tags table
            //       PreparedStatement checkTagStmt = conn.prepareStatement(
            //           "SELECT TagID FROM Tags WHERE TagName = ?");
            //       checkTagStmt.setString(1, tag);
            //       ResultSet checkTagRs = checkTagStmt.executeQuery();
            
            //       if (checkTagRs.next()) {
            //         // Tag already exists, use existing tag ID
            //         int tagID = checkTagRs.getInt("TagID");
            //         addTagStmt.setInt(2, tagID);
            //       } else {
            //         // Tag does not exist, insert new tag and use new tag ID
            //         PreparedStatement insertTagStmt = conn.prepareStatement(
            //             "INSERT INTO Tags (TagName) VALUES (?)",
            //             Statement.RETURN_GENERATED_KEYS);
            //         insertTagStmt.setString(1, tag);
            //         insertTagStmt.executeUpdate();
            //         ResultSet generatedKeys = insertTagStmt.getGeneratedKeys();
            //         if (generatedKeys.next()) {
            //           int tagID = generatedKeys.getInt(1);
            //           addTagStmt.setInt(2, tagID);
            //         }
            //         generatedKeys.close();
            //         insertTagStmt.close();
            //       }
            //       checkTagRs.close();
            //       checkTagStmt.close();
            //       addTagStmt.executeUpdate();
            //       addTagStmt.close();
            
            //     } catch (SQLException ex) {
            //       Label error = new Label("An error has occurred: " + ex.getMessage());
            //       recipeDetailsBox.getChildren().add(error);
            //     }
            //   });
            // });







          /**
           * Can only add existing :(
           */


          //   Button addTagButton = new Button("Add Tag");
          //   ComboBox<String> tagComboBox = new ComboBox<>();
          //   tagComboBox.getItems().add("New tag");
          //   recipeDetailsBox.getChildren().addAll(addTagButton);

          //   // Populate the ChoiceBox with pre-existing tags from the Tags table
          //   try {
          //     PreparedStatement getTagsStmt = conn.prepareStatement("SELECT * FROM Tags");
          //     ResultSet tagsRes = getTagsStmt.executeQuery();
          //     while (tagsRes.next()) {
          //       String tagName = tagsRes.getString("TagName");
          //       tagComboBox.getItems().add(tagName);
          //     }
          //     tagsRes.close();
          //     getTagsStmt.close();
          //   } catch (SQLException ex) {
          //     Label error = new Label("An error has occurred: " + ex.getMessage());
          //     recipeDetailsBox.getChildren().add(error);
          //   }

          //   addTagButton.setOnAction(event -> {
          //     // Prompt the user to enter a new tag or select an existing one

          //     ChoiceDialog<String> dialog = new ChoiceDialog<>("", tagComboBox.getItems());
          //     dialog.setTitle("Add Tag");
          //     dialog.setHeaderText("Choose or enter a tag");
          //     dialog.setContentText("Add Tag:");

          //     Optional<String> result = dialog.showAndWait();
          //     result.ifPresent(tag -> {
          //       // Add the selected or new tag to the recipe
          //       try {
          //         PreparedStatement addTagStmt = conn.prepareStatement(
          //              "INSERT INTO RecipeTags (RecID, TagID) VALUES (?, ?)");
          //         addTagStmt.setInt(1, id);

          //         // Check if the tag already exists in the Tags table
          //         PreparedStatement checkTagStmt = conn.prepareStatement(
          //             "SELECT TagID FROM Tags WHERE TagName = ?");
          //         checkTagStmt.setString(1, tag);
          //         ResultSet checkTagRs = checkTagStmt.executeQuery();

          //         if (checkTagRs.next()) {
          //           // Tag already exists, use existing tag ID
          //           int tagid = checkTagRs.getInt("TagID");
          //           addTagStmt.setInt(2, tagid);
          //         } else {
          //           // Tag does not exist, insert new tag and use new tag ID
          //           PreparedStatement insertTagStmt = conn.prepareStatement(
          //                 "INSERT INTO Tags (TagName) VALUES (?)",
          //                 Statement.RETURN_GENERATED_KEYS);
          //           insertTagStmt.setString(1, tag);
          //           insertTagStmt.executeUpdate();
          //           ResultSet generatedKeys = insertTagStmt.getGeneratedKeys();
          //           if (generatedKeys.next()) {
          //             int tagid = generatedKeys.getInt(1);
          //             addTagStmt.setInt(2, tagid);
          //           }
          //           generatedKeys.close();
          //           insertTagStmt.close();
          //         }
          //         checkTagRs.close();
          //         checkTagStmt.close();
          //         addTagStmt.executeUpdate();
          //         addTagStmt.close();

          //       } catch (SQLException ex) {
          //         Label error = new Label("An error has occurred: " + ex.getMessage());
          //         recipeDetailsBox.getChildren().add(error);
          //       }
          //     });
          // });




          /**
           * Can both add new and existing!!!!!
           */


          //  Button addTagButton = new Button("Add Tag");
          //  ComboBox<String> tagComboBox = new ComboBox<>();
          //  tagComboBox.getItems().add("Create a new Tag");
          //  recipeDetailsBox.getChildren().addAll(addTagButton, tagComboBox);
           
          //  // Populate the ChoiceBox with pre-existing tags from the Tags table
          //  try {
          //    PreparedStatement getTagsStmt = conn.prepareStatement("SELECT * FROM Tags");
          //    ResultSet tagsRes = getTagsStmt.executeQuery();
          //    while (tagsRes.next()) {
          //      String tagName = tagsRes.getString("TagName");
          //      tagComboBox.getItems().add(tagName);
          //    }
          //    tagsRes.close();
          //    getTagsStmt.close();
          //  } catch (SQLException ex) {
          //    Label error = new Label("An error has occurred: " + ex.getMessage());
          //    recipeDetailsBox.getChildren().add(error);
          //  }
           
          //  addTagButton.setOnAction(event -> {
          //    // Prompt the user to enter a new tag or select an existing one
          //    if (tagComboBox.getValue().equals("Create a new Tag")) {
          //      TextInputDialog dialog = new TextInputDialog();
          //      dialog.setTitle("Add Tag");
          //      dialog.setHeaderText("Enter a new tag");
          //      dialog.setContentText("Tag Name:");
           
          //      Optional<String> result = dialog.showAndWait();
          //      result.ifPresent(tag -> {
          //        // Check if the tag already exists
          //        try {
          //          PreparedStatement checkTagStmt = conn.prepareStatement(
          //                  "SELECT COUNT(*) AS count FROM Tags WHERE TagName = ?");
          //          checkTagStmt.setString(1, tag);
          //          ResultSet tagCountRes = checkTagStmt.executeQuery();
          //          if (tagCountRes.next() && tagCountRes.getInt("count") > 0) {
          //            // Tag already exists, show an error message
          //            Label error = new Label("Tag already exists.");
          //            recipeDetailsBox.getChildren().add(error);
          //            return;
          //          }
          //          tagCountRes.close();
          //          checkTagStmt.close();
          //        } catch (SQLException ex) {
          //          Label error = new Label("An error has occurred: " + ex.getMessage());
          //          recipeDetailsBox.getChildren().add(error);
          //          return;
          //        }
           
          //        // Add the new tag to the Tags table and the recipe
          //        try {
          //          PreparedStatement addTagStmt = conn.prepareStatement(
          //                  "INSERT INTO RecipeTags (RecID, TagID) VALUES (?, ?)");
          //          addTagStmt.setInt(1, id);
           
          //          PreparedStatement insertTagStmt = conn.prepareStatement(
          //                  "INSERT INTO Tags (TagName) VALUES (?)",
          //                  Statement.RETURN_GENERATED_KEYS);
          //          insertTagStmt.setString(1, tag);
          //          insertTagStmt.executeUpdate();
          //          ResultSet generatedKeys = insertTagStmt.getGeneratedKeys();
          //          if (generatedKeys.next()) {
          //            int tagid = generatedKeys.getInt(1);
          //            addTagStmt.setInt(2, tagid);
          //          }
          //          generatedKeys.close();
          //          insertTagStmt.close();
           
          //          addTagStmt.executeUpdate();
          //          addTagStmt.close();
           
          //          tagComboBox.getItems().add(tag);
          //          tagComboBox.setValue(tag);
           
          //        } catch (SQLException ex) {
          //          Label error = new Label("An error has occurred: " + ex.getMessage());
          //          recipeDetailsBox.getChildren().add(error);
          //        }
          //      });
          //    } else {
          //      String selectedTag = tagComboBox.getValue();
               
          //      // Check if the tag already exists for this recipe
          //      try {
          //        PreparedStatement checkTagStmt = conn.prepareStatement(
          //            "SELECT COUNT(*) AS count FROM RecipeTags rt "
          //            + "JOIN Tags t ON rt.TagID = t.TagID WHERE rt.RecID = ? AND t.TagName = ?");
          //        checkTagStmt.setInt(1, id);
          //        checkTagStmt.setString(2, selectedTag);
          //        ResultSet tagCountRes = checkTagStmt.executeQuery();
          //        if (tagCountRes.next() && tagCountRes.getInt("count") > 0) {
          //          // Tag already exists for this recipe, show an error message
          //          Label error = new Label("Tag already exists for this recipe.");
          //          recipeDetailsBox.getChildren().add(error);
          //          return;
          //        }
          //        tagCountRes.close();
          //        checkTagStmt.close();
          //      } catch (SQLException ex) {
          //        Label error = new Label("An error has occurred: " + ex.getMessage());
          //        recipeDetailsBox.getChildren().add(error);
          //        return;
          //      }

          //      // Add the selected tag to the recipe
          //      try {
          //        PreparedStatement addTagStmt = conn.prepareStatement(
          //                "INSERT INTO RecipeTags (RecID, TagID) VALUES (?, ?)");
          //        addTagStmt.setInt(1, id);
     
          //        // Get the ID of the selected tag
          //        PreparedStatement getTagIdStmt = conn.prepareStatement(
          //                "SELECT TagID FROM Tags WHERE TagName = ?");
          //        getTagIdStmt.setString(1, selectedTag);
          //        ResultSet tagIdRes = getTagIdStmt.executeQuery();
          //        if (tagIdRes.next()) {
          //          int tagid = tagIdRes.getInt("TagID");
          //          addTagStmt.setInt(2, tagid);
          //        }
          //        tagIdRes.close();
          //        getTagIdStmt.close();
     
          //        addTagStmt.executeUpdate();
          //        addTagStmt.close();
       
          //      } catch (SQLException ex) {
          //        Label error = new Label("An error has occurred: " + ex.getMessage());
          //        recipeDetailsBox.getChildren().add(error);
          //      }
          //    }
          //  });
