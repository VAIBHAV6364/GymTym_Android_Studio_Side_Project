package com.example.gymtym

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gymtym.ui.theme.GymtymTheme

// Data Models
data class Exercise(
    val name: String,
    val targetMuscle: String,
    val description: String,
    val setsReps: String = "4 Sets of 12 Reps"
)

data class CardioOption(
    val name: String,
    val duration: String,
    val settings: String
)

// Mock Data
val exercises = mapOf(
    "Chest" to listOf(
        Exercise("Bench Press", "Chest", "The bench press is an upper-body weight training exercise in which the trainee presses a weight upwards while lying on a weight training bench."),
        Exercise("Incline Dumbbell Press", "Chest", "Similar to bench press but on an incline bench to target upper chest."),
        Exercise("Cable Fly", "Chest", "An isolation exercise for chest using cable machine."),
        Exercise("Machine Press", "Chest", "A chest press performed on a machine for stability."),
        Exercise("Push Ups", "Chest", "A classic bodyweight exercise for chest and triceps.")
    ),
    "Back" to listOf(
        Exercise("Pull Ups", "Back", "A compound upper-body exercise where you pull yourself up using a bar."),
        Exercise("Lat Pulldown", "Back", "A cable exercise targeting the latissimus dorsi muscles."),
        Exercise("Seated Row", "Back", "A rowing exercise using a cable machine to target middle back."),
        Exercise("Deadlift", "Back", "A compound exercise that works the entire posterior chain."),
        Exercise("Straight Arm Pulldown", "Back", "An isolation exercise for the lats.")
    ),
    "Legs" to listOf(
        Exercise("Squats", "Legs", "The king of leg exercises, targeting quads, hamstrings, and glutes."),
        Exercise("Leg Press", "Legs", "A machine-based exercise for pushing weight with your legs."),
        Exercise("Lunges", "Legs", "An excellent exercise for leg stability and strength."),
        Exercise("Leg Curl", "Legs", "An isolation exercise for the hamstrings."),
        Exercise("Calf Raises", "Legs", "An exercise specifically for the calf muscles.")
    ),
    "Shoulders" to listOf(
        Exercise("Shoulder Press", "Shoulders", "Pressing weight overhead to build shoulder strength."),
        Exercise("Lateral Raises", "Shoulders", "Isolation exercise for the lateral deltoids."),
        Exercise("Front Raises", "Shoulders", "Isolation exercise for the anterior deltoids."),
        Exercise("Rear Delt Fly", "Shoulders", "Isolation exercise for the posterior deltoids.")
    ),
    "Arms" to listOf(
        Exercise("Bicep Curl", "Arms", "A classic arm exercise for building bicep size."),
        Exercise("Hammer Curl", "Arms", "A variation of the bicep curl targeting the brachialis."),
        Exercise("Tricep Pushdown", "Arms", "A cable exercise for the triceps."),
        Exercise("Skull Crushers", "Arms", "An isolation exercise for the triceps using a barbell or dumbbells.")
    )
)

val cardioOptions = listOf(
    CardioOption("Treadmill", "10-30 mins", "Incline: 5, Speed: 6 km/h"),
    CardioOption("Stationary Bike", "15-20 mins", "Resistance: Level 8"),
    CardioOption("Stairmaster", "10-15 mins", "Speed: Level 6"),
    CardioOption("Rowing Machine", "10 mins", "Resistance: Level 5"),
    CardioOption("Jump Rope", "5-10 mins", "Moderate pace"),
    CardioOption("Burpees", "5 mins", "3 sets of 15"),
    CardioOption("Mountain Climbers", "5 mins", "4 sets of 45 seconds")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GymtymTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "welcome") {
        composable("welcome") { WelcomeScreen(navController) }
        composable("workout_pref") { WorkoutPreferenceScreen(navController) }
        composable("cardio_pref") { CardioPreferenceScreen(navController) }
        composable("dashboard") { DashboardScreen(navController) }
        composable("exercise_detail/{muscle}/{exerciseName}") { backStackEntry ->
            val muscle = backStackEntry.arguments?.getString("muscle") ?: ""
            val exerciseName = backStackEntry.arguments?.getString("exerciseName") ?: ""
            val exercise = exercises[muscle]?.find { it.name == exerciseName }
            if (exercise != null) {
                ExerciseDetailScreen(navController, exercise)
            }
        }
        composable("cardio_plan") { CardioPlanScreen(navController) }
        composable("weekly_plan") { WeeklyPlanScreen(navController) }
    }
}

// 1. Welcome Screen
@Composable
fun WelcomeScreen(navController: NavHostController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.FitnessCenter,
                contentDescription = null,
                modifier = Modifier.size(100.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "GymTym",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Your AI-powered personal workout planner",
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(48.dp))
            Button(
                onClick = { navController.navigate("workout_pref") },
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                Text("Start Setup")
            }
        }
    }
}

// 2. Workout Preference Screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutPreferenceScreen(navController: NavHostController) {
    var selectedOption by remember { mutableStateOf("") }
    val options = listOf("One muscle group per day", "Two muscle groups per day", "Three muscle groups per day")

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Workout Preference") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "How do you prefer to train?",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "The app will generate daily workouts based on this preference.",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))

            options.forEach { option ->
                OutlinedButton(
                    onClick = { selectedOption = option },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = if (selectedOption == option) ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer) else ButtonDefaults.outlinedButtonColors()
                ) {
                    Text(option)
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { navController.navigate("cardio_pref") },
                enabled = selectedOption.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continue")
            }
        }
    }
}

// 3. Cardio Preference Screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardioPreferenceScreen(navController: NavHostController) {
    var selectedTime by remember { mutableStateOf("") }
    val options = listOf("10 minutes", "20 minutes", "30 minutes")

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Cardio Preference") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "How long do you want your cardio session to be?",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))

            options.forEach { option ->
                OutlinedButton(
                    onClick = { selectedTime = option },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = if (selectedTime == option) ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer) else ButtonDefaults.outlinedButtonColors()
                ) {
                    Text(option)
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { navController.navigate("dashboard") },
                enabled = selectedTime.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Go to Dashboard")
            }
        }
    }
}

// 4. Dashboard Screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavHostController) {
    val todaysMuscle = "Chest"
    val todaysExercises = exercises[todaysMuscle] ?: emptyList()

    Scaffold(
        topBar = {
            LargeTopAppBar(title = { Text("Dashboard") })
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
                    label = { Text("Today") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("cardio_plan") },
                    icon = { Icon(Icons.AutoMirrored.Filled.DirectionsRun, contentDescription = null) },
                    label = { Text("Cardio") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("weekly_plan") },
                    icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                    label = { Text("Weekly") }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            item {
                Text(
                    "Today's Workout Plan",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
                Text(
                    "$todaysMuscle Day",
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            items(todaysExercises) { exercise ->
                ExerciseCard(exercise) {
                    navController.navigate("exercise_detail/$todaysMuscle/${exercise.name}")
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun ExerciseCard(exercise: Exercise, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Image Placeholder
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Image, contentDescription = null, tint = Color.Gray)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(exercise.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(exercise.targetMuscle, color = Color.Gray, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onClick,
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                ) {
                    Text("View Exercise", fontSize = 12.sp)
                }
            }
        }
    }
}

// 5. Exercise Detail Screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(navController: NavHostController, exercise: Exercise) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(exercise.name) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Target Muscle: ${exercise.targetMuscle}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Suggestion: ${exercise.setsReps}", fontWeight = FontWeight.Medium)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Description", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(exercise.description, lineHeight = 20.sp)
        }
    }
}

// 6. Cardio Plan Screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardioPlanScreen(navController: NavHostController) {
    val randomCardio = cardioOptions.shuffled().take(3)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Cardio Plan") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            item {
                Text(
                    "Recommended Cardio for Today",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
            items(randomCardio) { cardio ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(cardio.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Duration: ${cardio.duration}")
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(cardio.settings)
                        }
                    }
                }
            }
        }
    }
}

// 7. Weekly Workout Plan Screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyPlanScreen(navController: NavHostController) {
    val weekDays = listOf(
        "Monday" to "Chest",
        "Tuesday" to "Back",
        "Wednesday" to "Legs",
        "Thursday" to "Shoulders",
        "Friday" to "Arms",
        "Saturday" to "Cardio",
        "Sunday" to "Rest"
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Weekly Plan") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            items(weekDays) { (day, focus) ->
                ListItem(
                    headlineContent = { Text(day, fontWeight = FontWeight.Bold) },
                    supportingContent = { Text(focus) },
                    trailingContent = {
                        Icon(
                            imageVector = when(focus) {
                                "Rest" -> Icons.Default.Bedtime
                                "Cardio" -> Icons.AutoMirrored.Filled.DirectionsRun
                                else -> Icons.Default.FitnessCenter
                            },
                            contentDescription = null
                        )
                    }
                )
                HorizontalDivider()
            }
        }
    }
}
