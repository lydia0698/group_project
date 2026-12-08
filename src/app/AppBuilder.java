package app;

import data_access.JsonPantryRepository;
import data_access.TheMealDbGateway;
import data_access.CachingRecipeGateway;
import use_case.recipe.RecipeGateway;
import data_access.FoodKeeperDataAccessObject;
import use_case.track_expiration.ShelfLifeDataAccessInterface;

import interface_adapter.generate_shopping_list.GenerateShoppingListController;
import interface_adapter.generate_shopping_list.GenerateShoppingListPresenter;
import interface_adapter.generate_shopping_list.GenerateShoppingListViewModel;

import interface_adapter.manage_pantry.ManagePantryController;
import interface_adapter.manage_pantry.ManagePantryPresenter;
import interface_adapter.manage_pantry.ManagePantryViewModel;

import interface_adapter.search_shopping_recipes.SearchShoppingRecipesController;
import interface_adapter.search_shopping_recipes.SearchShoppingRecipesPresenter;
import interface_adapter.search_shopping_recipes.SearchShoppingRecipesViewModel;

import interface_adapter.track_expiration.TrackExpirationController;
import interface_adapter.track_expiration.TrackExpirationPresenter;
import interface_adapter.track_expiration.TrackExpirationViewModel;

import use_case.generate_shopping_list.GenerateShoppingListInteractor;
import use_case.manage_pantry.ManagePantryInteractor;
import use_case.pantry.PantryRepository;
import use_case.search_shopping_recipes.SearchShoppingRecipesInteractor;
import use_case.track_expiration.TrackExpirationInteractor;

import view.MainFrame;
import view.ManagePantryView;
import view.ShoppingListView;
import view.TrackExpirationView;
import interface_adapter.search_recipes.SearchRecipesController;
import interface_adapter.search_recipes.SearchRecipesPresenter;
import interface_adapter.search_recipes.SearchRecipesViewModel;
import use_case.search_recipes.SearchRecipesInteractor;
import view.SearchRecipesView;
import interface_adapter.common.UiExecutor;
import view.threading.SwingUiExecutor;
import interface_adapter.common.BackgroundTaskExecutor;
import view.threading.SwingBackgroundTaskExecutor;

public class AppBuilder {

    public static MainFrame build() {
        UiExecutor uiExecutor = new SwingUiExecutor();
        BackgroundTaskExecutor backgroundExecutor =
                new SwingBackgroundTaskExecutor(uiExecutor);

        // Shared pantry repository
        PantryRepository repository = new JsonPantryRepository();

        ShelfLifeDataAccessInterface shelfLifeDataAccess =
                new FoodKeeperDataAccessObject();

        // UC1: Manage Pantry
        ManagePantryViewModel pantryViewModel =
                new ManagePantryViewModel();

        ManagePantryPresenter pantryPresenter =
                new ManagePantryPresenter(pantryViewModel);

        ManagePantryInteractor pantryInteractor =
                new ManagePantryInteractor(repository, pantryPresenter);

        ManagePantryController pantryController =
                new ManagePantryController(pantryInteractor);

        ManagePantryView pantryView =
                new ManagePantryView(pantryController, pantryViewModel);

        // UC3: Generate Shopping List
        GenerateShoppingListViewModel shoppingViewModel =
                new GenerateShoppingListViewModel();

        GenerateShoppingListPresenter shoppingPresenter =
                new GenerateShoppingListPresenter(
                        shoppingViewModel,
                        uiExecutor);

        TheMealDbGateway recipeGateway = new TheMealDbGateway();
        // Share recipe-detail caching across UC2 and UC3. Searches stay live.
        RecipeGateway cachedRecipeGateway =
                new CachingRecipeGateway(recipeGateway);

        // UC2: Search Recipes by Pantry Ingredients
        SearchRecipesViewModel recipesViewModel =
                new SearchRecipesViewModel();

        SearchRecipesPresenter recipesPresenter =
                new SearchRecipesPresenter(recipesViewModel, uiExecutor);

        SearchRecipesInteractor recipesInteractor =
                new SearchRecipesInteractor(
                        repository,
                        recipeGateway,
                        cachedRecipeGateway,
                        recipesPresenter);

        SearchRecipesController recipesController =
                new SearchRecipesController(recipesInteractor);

        SearchRecipesView recipesView =
                new SearchRecipesView(
                        recipesController,
                        recipesViewModel);

        GenerateShoppingListInteractor shoppingInteractor =
                new GenerateShoppingListInteractor(
                        repository,
                        cachedRecipeGateway,
                        shoppingPresenter
                );

        GenerateShoppingListController shoppingController =
                new GenerateShoppingListController(
                        shoppingInteractor);

        // UC3: Search Recipes by Name
        SearchShoppingRecipesViewModel searchViewModel =
                new SearchShoppingRecipesViewModel();

        SearchShoppingRecipesPresenter searchPresenter =
                new SearchShoppingRecipesPresenter(
                        searchViewModel,
                        uiExecutor);

        SearchShoppingRecipesInteractor searchInteractor =
                new SearchShoppingRecipesInteractor(
                        recipeGateway,
                        searchPresenter);

        SearchShoppingRecipesController searchController =
                new SearchShoppingRecipesController(
                        searchInteractor);

        ShoppingListView shoppingView =
                new ShoppingListView(
                        shoppingController,
                        shoppingViewModel,
                        searchController,
                        searchViewModel,
                        backgroundExecutor);

        // UC4: Track Expiration Dates
        TrackExpirationViewModel expirationViewModel =
                new TrackExpirationViewModel();

        TrackExpirationPresenter expirationPresenter =
                new TrackExpirationPresenter(expirationViewModel);

        // Create interactor with three arguments
        TrackExpirationInteractor expirationInteractor =
                new TrackExpirationInteractor(
                        repository,
                        expirationPresenter,
                        shelfLifeDataAccess
                );

        TrackExpirationController expirationController =
                new TrackExpirationController(expirationInteractor);

        TrackExpirationView expirationView =
                new TrackExpirationView(
                        expirationController,
                        expirationViewModel
                );

        // Build main window
        MainFrame mainFrame = new MainFrame(pantryView);

        mainFrame.addRecipesTab(recipesView);
        mainFrame.addShoppingListTab(shoppingView);
        mainFrame.addExpirationTab(expirationView);

        return mainFrame;
    }
}
