## Authors
<p>Email (as appearing in moodle): dimaku@jmc.ac.il</p>

<p>Email (as appearing in moodle): ilyaki@jmc.ac.il</p>


## Remarks

`utils/DatabaseInit` populates the database with some initial values so everything works fine with a blank database.

it also adds a pre-registered user with Admin role.
username / email = admin@admin
password = admin

We also created a gmail account to test google auth 
(it still works for every gmail for some reason)
mail = ex4authtest@gmail.com
password = testTEST$$$


# Playlist Creator

An interactive web application to discover, buy, organize, and share music with a vibrant community of fellow fans.

---

## Features

- **Shop & Preview**  
  Browse a catalog of tracks by category and author, preview any song instantly in-browser, and add to your cart for purchase.

- **Purchased Songs & Playlist Builder**  
  All purchased tracks appear in your personal collection. Create custom playlists with drag-and-drop reordering, inline add/remove controls, and rename at any time.

- **Social Sharing & Community**  
  Make any playlist public or keep it private. Public playlists are surfaced in the Community hub, where users can:
  - **Like** your mixes  
  - **Comment** directly on playlists  
  - **Follow** fellow curators and discover their latest creations
  - **Sort** the public playlists by newest, alphabetic, most liked and most comments
  - **Search query** for an playlist or a username by text (or atleast find something close to that)


## **Project Structure**

The project is structured to maintain clear separation of concerns, with each folder and file serving a specific purpose. Below is a general description of the main components of the project:

### **1. `models/`**
This folder contains the JPA database classes.

### **2. `controllers/`**
This folder contains the **routes** for handling requests, responses, and interactions between the frontend and database.

### **3. `service/`**
This folder contains the **application logic** used by the controllers.

### **4. `exceptions/`**
This folder contains all the custom made exceptions.

### **5. `configs, utils, validators/`**
Those folders contain utility classes and functions for overall use.

### **6. `resources/`**
This folder contains all the html, javascript and static files.


### **HTML Layout**
The app uses **Thymeleaf** to dynamically render pages and support responsive designs using **Bootstrap**.

`login.html and register.html`: login and registration pages.

`playlist-list.html`: Users home page, containing own playlist as well as community made liked ones.

`playlist-edit.html`: Playlist edit page.

`shop.html`: Shop page where users can get new songs.

`purchased.html`: User song management page, add songs to playlists or listen to them individually.

`admin.html, adminCategories, adminUsers`: Admin pages where admins can manage songs, users and song categories.

`community.html`: Community page where users can listen, like and leave comments on other peoples playlists.

`defaultError, genericError, noAccess, notFound`: Error pages.

### **Thymeleaf fragments**

`errorModal.html`: Contains a Bootstrap modal for showing customizable errors.

`logo.html`: a fragment of the websites logo.

`navbar.html`: Contains a Bootstrap horizontal navbar.

`sidebar.html`: Contains a Bootstrap vertical navbar.

`player.html`: Contains the music player, with options to play previous, next, play and stop ...

`playlistModal.html`: Utility Bootstrap modal to help with playlist creating and adding songs.

`toast.html`: A customizable Bootstrap toast.

---

### **Models**
Definitions of used data structures

`Category.java`: Holds all available categories to set the songs.

`Comment.java`: Holds all comments posted on playlists.

`Song.java`: Holds all data for a song.

`User.java`: Holds all data related to the user.

`UserLikes.java`: Holds all like-playlist relationship ids.

`UserPlaylist.java`: Holds all users playlists with related data.

`UserPurchase.java`: Tracks which songs each user purchased.

`UserRole.java`: Contains all roles available to users.

`UserDTO.java, PlaylistDto, PlaylistForm`: utility classes for easy of data transfer.

For more in depth explanation refer to each individual file.

---

### **Controllers**

`MainController.java`: Responsible for login, registration and home pages.

`ShopController.java`: Responsible for shop page.

`PlaylistController.java`: Responsible for playlist related operations.

`PlaylistApiController.java`: REST API Controller for playlist related operations.

`CommunityMadeController.java`: Responsible for community page.


---
### **Utils**

`Author.java`: A small helper DTO for about page.

`DatabaseInit.java`: Initialize the DB in the first run, populates songs from audio folder in resources, categories, roles and sets the admin profile.

`PlaylistComparators.java`: An helper class to sort Playlists DTOs by comparators, used in the community page for the sort selector.

`ShoppingCart.java`: An session scope to hold the Users cart information.

`ToastMessage.java`: A small class for bootstrap toast data transfering.



### **JavaScript Modules**

`favoritesPlaylist.js` : Used inside the Purchased page, handles the Add/Remove, Creating playlists, filtering Playlists names.
                         Uses the api.js to call for the updates.


`player.js`            : The core audio playback engine used across pages.
                         Provides two main entry points:
                         Play All: load an entire playlist JSON and start at index 0.
                         Play Track: inject a single-item playlist (or resume an in-context playlist) at the clicked index.

                         
`playlist-edit.js`     : Enables drag-and-drop reordering and inline controls on the “Edit Playlist” page.


`playlistReview.js`    : Uses Rest-Api for the like/unlike buttons so the page won't refresh on audio play.

  #### **Modules Folder**

  `api.js`   : Module for API calls, for adding/removing songs and creating/deleting playlists through the Purchased page.
  

  `ui.js`    : Module for UI changes inside the Purchased page modal, for visual on the songs in the playlist status.
  

  `toast.js` : Module for toast messages accross the pages.

---

## **Running the Application**

Prerequisites:


  Java 17 SDK or later installed (verify with java -version)
  Maven 3.6+ (or Gradle) on your PATH (mvn -v)
  A relational database (e.g. MySQL, PostgreSQL) up and running
  (Optional) Docker for spinning up a database container

Configure Database Connection:


  Edit src/main/resources/application.properties (or application.yml) to point at your database:
  spring.datasource.url=jdbc:mysql://localhost:3306/your_db_name
  spring.datasource.username=your_user
  spring.datasource.password=your_password
  spring.jpa.hibernate.ddl-auto=update
  spring.jpa.show-sql=true

Run the App:


  Using Maven: mvn spring-boot:run
  Or run the Ex4Application.java class inside java.Ilya_Dima.ex4
  
