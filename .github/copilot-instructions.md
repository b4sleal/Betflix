# Betflix - Casino Games Android App

## MCP Server Usage Guidelines

### Research & Documentation (Perplexity MCP)
**When to use**: Technical research, API documentation, Android best practices, game logic algorithms
- **Research blackjack rules**: Use `perplexity_research` for comprehensive game mechanics with citations
- **Android API questions**: Use `perplexity_ask` for quick conversational answers about SDK features
- **Design pattern research**: Use `perplexity_reason` for architectural decisions and trade-offs
- **Web search**: Use `perplexity_search` for finding Android libraries, tutorials, or Stack Overflow solutions

**Examples**:
```
- "Research Android card animation techniques with hardware acceleration"
- "Find best practices for ViewPropertyAnimator performance optimization"
- "Search for blackjack probability calculations and ace handling logic"
```

### UI Components & Design (21st Magic MCP)
**When to use**: Building new UI components, refining existing views, finding design inspiration
- **Build new components**: Use `21st_magic_component_builder` for buttons, cards, betting UI, game controls
- **Design inspiration**: Use `21st_magic_component_inspiration` before implementing to explore existing patterns
- **Refine existing UI**: Use `21st_magic_component_refiner` to improve visual appeal of current components

**Examples**:
```
- "Build a casino-style chip selector with denominations"
- "Find inspiration for animated card flip components"
- "Refine the betting controls UI to match casino aesthetics"
```

### Icons & Visual Assets (Icons8 MCP)
**When to use**: Need icons for game controls, UI elements, card suits, chip denominations
- **Search icons**: Use `icons8_search_icons` with clear descriptive terms (e.g., "poker chip", "playing card")
- **Get PNG format**: Use `icons8_get_icon_png_url` when SVG isn't suitable for Android drawables
- **Browse categories**: Use `icons8_list_categories` to discover icon themes for casino UI

**Platform preferences**: Search for "android" or "material" style icons for consistency

**Examples**:
```
- "Find casino chip icons in different colors for betting denominations"
- "Search for card suit symbols (hearts, diamonds, clubs, spades)"
- "Get dealer/croupier icons for game UI"
```

### Documentation & Libraries (Context7 MCP)
**When to use**: Need up-to-date documentation for Android libraries or frameworks
- **Library docs**: Use `resolve-library-id` first, then `get-library-docs` for detailed API reference
- **Focus on topics**: Specify component type (e.g., "ViewPropertyAnimator", "ConstraintLayout")

**Supported libraries**: Material Components, Jetpack Navigation, Lifecycle, AndroidX libraries

**Examples**:
```
- "Get documentation for androidx.navigation fragment navigation"
- "Fetch Material Components documentation focused on animations"
```

### File Operations (Desktop Commander MCP)
**When to use**: Advanced file operations, batch processing, search across codebase
- **Search code**: Use `start_search` for finding patterns across multiple files
- **File analysis**: Use `read_file` for examining layouts, Java files, resources
- **Batch operations**: Use `write_file` with chunking for large file generation

**Critical**: Use absolute paths with Windows backslashes for this project

### Code Analysis & Memory (Memory MCP)
**When to use**: Track architecture decisions, maintain context across sessions
- **Knowledge graph**: Use `create_entities` to document key architecture patterns
- **Add observations**: Use `add_observations` to record implementation notes
- **Search context**: Use `search_nodes` to recall previous decisions

**Examples**:
```
- Create entity: "BlackJack Game Architecture" with MVC pattern observations
- Track relationships between GameEngine, DeckManager, and CardView
```

### UI Generation (UI-Gen MCP)
**When to use**: Generate UI components quickly for prototyping
- **Component types**: Specify Android component types (Button, CardView, ConstraintLayout)
- **Style preferences**: Request Material Design or casino-themed styling

### Testing (Playwright MCP - for web testing only)
**Not applicable** for native Android development - use Android instrumentation tests instead

## Project Architecture

**Type**: Native Android app (Java, single-module)  
**Package**: `com.example.betflix`  
**Build**: Gradle with Kotlin DSL, AGP 8.12.0, min SDK 33, target SDK 36

### Navigation Structure
- **Main Container**: `MainActivity` with bottom navigation + single `NavHostFragment`
- **Navigation Graph**: `res/navigation/mobile_navigation.xml` - defines all app routes
- **Bottom Nav Items**: Home, Games, Dashboard, Profile (see `res/menu/bottom_nav_menu.xml`)

The app uses Jetpack Navigation Component. To navigate between screens:
```java
Navigation.findNavController(view).navigate(R.id.navigation_target);
```

### Module Organization

```
app/src/main/java/com/example/betflix/
├── MainActivity.java          # Entry point with NavController setup
├── ui/                        # Main screen fragments (MVVM pattern)
│   ├── home/                  # Game launcher hub
│   ├── games/                 # Games library view
│   ├── dashboard/             # Stats/leaderboard
│   └── notifications/         # User profile
└── games/                     # Individual game implementations
    ├── Common.java            # Shared score state (SCORE = 1000)
    ├── BlackJack/
    ├── Poker/
    ├── Roulette/
    └── Slots/
        └── SlotsViewScroller/  # Custom animation views
```

**Critical**: Game fragments live under `games/` package, NOT `ui/`. Main screens use `ui/` with MVVM (Fragment + ViewModel + ViewBinding).

## BlackJack Game Architecture (Primary Focus)

### MVC Pattern for Game Implementation
The BlackJack game follows a Model-View-Controller pattern with Android-specific adaptations:

**Model Layer** (`games/BlackJack/model/` - create if needed):
- `GameEngine`: Core blackjack rule enforcement and state management
- `DeckManager`: Singleton for card shuffling, dealing, and deck state
- `ScoreCalculator`: Hand value computation with Ace handling logic
- `GameStateManager`: Persistent state using SharedPreferences

**View Layer** (`games/BlackJack/views/` - custom views):
- `CustomTableView`: Extends ViewGroup for card positioning on game surface
- `CardView`: Individual card with flip/movement animation capabilities
- `ChipView`: Betting interface with visual feedback

**Controller Layer**:
- `BlackJackFragment`: Lifecycle management and input coordination
- `GameControlsFragment`: Hit/Stand/Double buttons with state-aware visibility

### Animation System Architecture

**Core Animation Classes** (create in `games/BlackJack/animation/`):
```java
public class AnimationController {
    private Queue<Runnable> animationQueue = new LinkedList<>();
    private boolean isAnimating = false;
    
    public void enqueueAnimation(Runnable animation) {
        animationQueue.offer(animation);
        if (!isAnimating && !animationQueue.isEmpty()) {
            isAnimating = true;
            animationQueue.poll().run();
        }
    }
}

public class CardAnimator {
    private static final int DEAL_DURATION = 300;
    private static final int FLIP_DURATION = 400;
    
    // Card dealing with curved trajectory
    public void animateDeal(CardView card, Point startPos, Point endPos, 
                           AnimationListener listener) { }
    
    // 3D Y-axis rotation for card flip
    public void animateFlip(CardView card, boolean showFace, 
                           AnimationListener listener) { }
}
```

**Animation Performance Rules**:
- Use `LAYER_TYPE_HARDWARE` during animations
- Target 60 FPS on mid-range devices
- Queue system prevents overlapping animations
- Always cancel animations in `onPause()` to prevent memory leaks

### State Management Pattern
```java
public abstract class GameState {
    public abstract void onEnter(GameEngine engine);
    public abstract void handlePlayerAction(PlayerAction action);
    public abstract void onExit(GameEngine engine);
}

// Implement states: DealingState, PlayerTurnState, DealerTurnState, GameOverState
```

### Performance Optimization Patterns

**Bitmap Management**:
```java
// Use BitmapFactory.Options for card loading
BitmapFactory.Options options = new BitmapFactory.Options();
options.inBitmap = getReusableBitmap(targetWidth, targetHeight);
options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
```

**Object Pooling** (create `CardPool` class):
```java
public class CardPool {
    private Stack<CardView> availableCards = new Stack<>();
    private static final int POOL_SIZE = 52;
    
    public CardView acquireCard() { 
        return availableCards.isEmpty() ? new CardView(context) : availableCards.pop();
    }
    
    public void releaseCard(CardView card) {
        card.reset();
        availableCards.push(card);
    }
}
```

### Screen Adaptation Pattern
```java
private void calculateCardDimensions() {
    DisplayMetrics metrics = getResources().getDisplayMetrics();
    int screenWidth = metrics.widthPixels;
    cardWidth = screenWidth / 8; // Ensure 8 cards fit horizontally
    cardHeight = (int)(cardWidth * 1.4f); // Maintain aspect ratio
}
```

### State Preservation (Critical for Lifecycle)
```java
@Override
protected void onSaveInstanceState(Bundle outState) {
    super.onSaveInstanceState(outState);
    outState.putSerializable("game_state", gameEngine.getCurrentGameState());
    outState.putIntArray("player_cards", playerHand.getCardIds());
    outState.putIntArray("dealer_cards", dealerHand.getCardIds());
}
```

## Development Patterns

### ViewBinding Usage
All fragments use ViewBinding (enabled in `app/build.gradle.kts`):
```java
private FragmentHomeBinding binding;

public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
    binding = FragmentHomeBinding.inflate(inflater, container, false);
    View root = binding.getRoot();
    
    // Access views via binding
    binding.someView.doSomething();
    
    return root;
}

@Override
public void onDestroyView() {
    super.onDestroyView();
    binding = null;  // Always null out binding to prevent leaks
}
```

### Fragment Navigation Pattern
From `HomeFragment`: Game launchers use ImageButtons navigating to game fragments:
```java
ImageButton roulette = root.findViewById(R.id.roulette_button);
roulette.setOnClickListener(v ->
    Navigation.findNavController(v).navigate(R.id.navigation_roulette)
);
```

### Custom View Pattern (Slots Scroller)
Game-specific views like `SlotsScroller` follow this structure:
- Extend `FrameLayout`, inflate child layout in `init()`
- Handle preview mode: `if (isInEditMode())` to prevent NPE in Android Studio
- Use `post()` for layout-dependent operations (e.g., `getHeight()`)
- Animation callbacks interface: `IEventEnd` for game logic completion

**BlackJack Custom Views** should follow similar pattern:
```java
public class CardView extends View implements AnimationListener {
    private Card card;
    private boolean faceUp;
    private Paint cardPaint;
    private RectF cardBounds;
    
    @Override
    protected void onDraw(Canvas canvas) {
        drawCardBackground(canvas);
        if (faceUp) {
            drawCardFace(canvas);
        } else {
            drawCardBack(canvas);
        }
    }
    
    // Handle preview mode
    public CardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        if (isInEditMode()) return;
        init(context);
    }
}
```

## Build & Run

### Dependencies
Managed via `gradle/libs.versions.toml`:
- Material Components 1.13.0
- Navigation Components 2.6.0
- Lifecycle (LiveData/ViewModel) 2.6.1

### Commands (run in project root)
```powershell
# Build debug APK
.\gradlew assembleDebug

# Install on connected device
.\gradlew installDebug

# Run tests
.\gradlew test           # Unit tests
.\gradlew connectedAndroidTest  # Instrumentation tests

# Clean build
.\gradlew clean
```

### Key Gradle Files
- **Version catalog**: `gradle/libs.versions.toml` - update dependencies here
- **App config**: `app/build.gradle.kts` - change SDK versions, features, dependencies
- **Project setup**: `settings.gradle.kts` - manages repository sources (Google/Maven)

## Project-Specific Conventions

### Game Fragment Template
New game fragments should follow this boilerplate (see `BlackJackFragment`, `SlotsFragment`):
- Package: `com.example.betflix.games.GameName`
- Empty constructor required
- Factory method `newInstance()` for arguments
- Layout: `fragment_game_name.xml`

### Global State
- **Score Management**: `Common.SCORE` static field (initial value: 1000)
- Add game-specific state to `games/Common.java` as needed

### Resource IDs
- Navigation IDs must match between `mobile_navigation.xml` and `bottom_nav_menu.xml`
- Format: `navigation_<screen_name>` (lowercase with underscores)

## Adding New Features

### New Game
1. Create package: `app/src/main/java/com/example/betflix/games/GameName/`
2. Create fragment extending `Fragment` with factory method
3. Add layout: `app/src/main/res/layout/fragment_game_name.xml`
4. Register in `mobile_navigation.xml`:
   ```xml
   <fragment android:id="@+id/navigation_game_name"
             android:name="com.example.betflix.games.GameName.GameNameFragment"
             android:label="Game Name"
             tools:layout="@layout/fragment_game_name" />
   ```
5. Add launcher in `HomeFragment` or `GamesFragment`

### New Bottom Nav Item
1. Add item to `res/menu/bottom_nav_menu.xml` with matching `android:id`
2. Create fragment in `ui/<screen_name>/` with ViewModel
3. Register fragment in `mobile_navigation.xml`
4. No code changes needed - `NavigationUI.setupWithNavController()` auto-wires it

## BlackJack Visual Design Guidelines

### Card Rendering System
- **Bitmap Resources**: Use vector drawables for scalability across screen densities
- **Memory Management**: Implement LRU cache for card bitmaps with automatic cleanup
- **Format**: Use RGB_565 for cards without alpha channel to reduce memory

### Table Layout (ConstraintLayout-based)
- **Dealer Area**: Top 30% of screen with clear card positioning
- **Player Area**: Bottom 40% with betting circle and card arrangement
- **Control Area**: Bottom navigation-style buttons (48dp minimum touch targets)
- **Color Scheme**: Deep green felt background, gold accents, high contrast text

### Touch Interaction Requirements
```java
public class GameGestureDetector extends GestureDetector.SimpleOnGestureListener {
    @Override
    public boolean onSingleTapUp(MotionEvent e) {
        View touchedView = findViewAt(e.getX(), e.getY());
        if (touchedView instanceof CardView) {
            handleCardTap((CardView) touchedView);
        }
        return true;
    }
}
```

## BlackJack Implementation Timeline

### Phase 1: Foundation
- Core game logic (`GameEngine`, `DeckManager`, `ScoreCalculator`)
- Basic UI layout with card rendering
- State management architecture

### Phase 2: Animation System
- Card dealing and flipping animations with queue management
- Chip movement and betting animations
- ViewPropertyAnimator for 60 FPS performance

### Phase 3: Polish & Optimization
- Bitmap pooling and memory optimization
- Performance profiling on low-end devices (1GB RAM target)
- Lifecycle state preservation testing

## MCP Workflow Patterns

### Pattern 1: Researching New Feature Implementation
1. **Research** with Perplexity: `perplexity_research("Android card dealing animation techniques")`
2. **Find icons** with Icons8: `icons8_search_icons("playing cards")`
3. **Build UI** with Magic: `21st_magic_component_builder("animated card component")`
4. **Document** with Memory: `create_entities("CardDealingAnimation")` with implementation notes

### Pattern 2: Improving Existing UI
1. **Inspect** with Desktop Commander: `read_file("app/src/main/res/layout/fragment_black_jack.xml")`
2. **Get inspiration** with Magic: `21st_magic_component_inspiration("casino betting interface")`
3. **Refine** with Magic: `21st_magic_component_refiner("current betting UI code")`
4. **Search icons** with Icons8: `icons8_search_icons("casino chips")`

### Pattern 3: Architecture Research & Design
1. **Reason** with Perplexity: `perplexity_reason("best state management pattern for Android games")`
2. **Get docs** with Context7: `resolve-library-id("androidx") -> get-library-docs("lifecycle")`
3. **Document decision** with Memory: `add_observations("StateManagement", "Using State pattern for game flow")`

### Pattern 4: Finding Resources
1. **Search codebase** with Desktop Commander: `start_search(pattern="GameEngine", searchType="content")`
2. **Web research** with Perplexity: `perplexity_search("Android ViewPropertyAnimator examples")`
3. **Library docs** with Context7: `get-library-docs("/androidx/navigation", topic="fragments")`

## MCP Best Practices

### Desktop Commander Rules
- **Always use absolute paths**: `c:\Users\Awais\AndroidStudioProjects\Betflix\app\src\main\...`
- **Search before creating**: Use `start_search` to check if classes/patterns already exist
- **Chunk large files**: Write files in 25-30 line chunks using `mode: 'append'`
- **File analysis workflow**: For CSV/JSON data, use `start_process("python3 -i")` + `interact_with_process`

### Perplexity Rules
- **Research first**: Before implementing complex features, use `perplexity_research` for comprehensive understanding
- **Ask for clarification**: Use `perplexity_ask` for quick Android API questions
- **Reason through decisions**: Use `perplexity_reason` for architecture trade-offs
- **Always cite sources**: Research mode provides citations - reference them in code comments

### Icons8 Rules
- **Search with clear terms**: "casino chip red", not just "chip"
- **Platform consistency**: Filter by "material" or "android" style when available
- **Multiple searches**: Try variations (e.g., "playing card", "poker card", "card game")
- **Format selection**: Use PNG URL for Android drawables, SVG for vector assets

### 21st Magic Rules
- **Inspiration before building**: Check `component_inspiration` first to avoid reinventing wheels
- **Specific component types**: Be clear - "Material Design chip selector" not "chip thing"
- **Refine iteratively**: Use `component_refiner` multiple times with feedback
- **Casino aesthetics**: Always specify "casino-themed" or "gambling UI" for brand consistency

### Context7 Rules
- **Resolve first**: Always call `resolve-library-id` before `get-library-docs`
- **Focus topics**: Specify exact API area (e.g., "navigation", "animations", "lifecycle")
- **Use for dependencies**: Check Material Components, Navigation, Lifecycle documentation
- **Format**: Library IDs use format `/org/project` or `/org/project/version`

### Memory MCP Rules
- **Document architecture**: Create entities for major components (GameEngine, AnimationController)
- **Track relationships**: Link related components (GameEngine -> DeckManager -> Card)
- **Add observations**: Record why decisions were made, not just what was done
- **Search before asking**: Use `search_nodes` to find previous context before re-researching

## Development Workflow with MCP

### Starting New BlackJack Feature
1. **Research** game mechanics and Android patterns (Perplexity)
2. **Search** existing codebase for similar implementations (Desktop Commander)
3. **Get documentation** for required Android libraries (Context7)
4. **Find icons** and visual assets needed (Icons8)
5. **Build/refine** UI components (21st Magic)
6. **Document** decisions in knowledge graph (Memory)

### Debugging Issues
1. **Search** codebase for error patterns (Desktop Commander)
2. **Research** Android troubleshooting (Perplexity Search)
3. **Check** library documentation (Context7)
4. **Review** previous solutions in knowledge graph (Memory)

### Optimizing Performance
1. **Research** optimization techniques (Perplexity Research)
2. **Analyze** file structure and code patterns (Desktop Commander)
3. **Get** framework best practices (Context7)
4. **Document** optimization results (Memory)
