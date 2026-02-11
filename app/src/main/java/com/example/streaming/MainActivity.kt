
package com.example.streaming

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.unit.sp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.streaming.data.Track
import com.example.streaming.ui.theme.*
import com.example.streaming.ui.viewmodel.FlowState
import com.example.streaming.ui.viewmodel.FlowViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(typography = Typography) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ExampleDark
                ) {
                    ExampleFlowScreen()
                }
            }
        }
    }
}

@Composable
fun ExampleFlowScreen(viewModel: FlowViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(ExampleDark)) {
        when (val s = state) {
            is FlowState.Loading -> LoadingView()
            is FlowState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(ExampleOrange.copy(alpha = 0.15f), ExampleDark)
                            )
                        )
                        .padding(horizontal = 16.dp)
                ) {
                    HeaderSection()
                    TrackList(s.tracks, onTrackClick = { viewModel.selectTrack(it) })
                }

                // Immersive Detail Overlay
                AnimatedVisibility(
                    visible = s.selectedTrack != null,
                    enter = slideInVertically(initialOffsetY = { it }),
                    exit = slideOutVertically(targetOffsetY = { it })
                ) {
                    s.selectedTrack?.let { track ->
                        TrackDetailScreen(
                            track = track,
                            onBack = { viewModel.selectTrack(null) },
                            onLike = { viewModel.toggleLike(track.id) }
                        )
                    }
                }
            }
            is FlowState.Error -> ErrorView(s.message) { viewModel.loadTracks() }
        }
    }
}

@Composable
fun TrackDetailScreen(track: Track, onBack: () -> Unit, onLike: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ExampleDark)
            .padding(24.dp)
    ) {
        IconButton(onClick = onBack, modifier = Modifier.padding(bottom = 16.dp)) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = ExampleTextPrimary)
        }

        AsyncImage(
            model = track.coverUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = track.title, style = MaterialTheme.typography.headlineMedium)
                Text(text = track.artist, style = MaterialTheme.typography.titleLarge, color = ExampleOrange)
            }
            IconButton(onClick = onLike) {
                Icon(
                    imageVector = if (track.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (track.isLiked) ExampleOrange else ExampleTextSecondary,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Genre: ${track.genre}", style = MaterialTheme.typography.bodyMedium)
        Text(text = "Duration: ${track.duration}", style = MaterialTheme.typography.bodyMedium)
        
        Spacer(modifier = Modifier.weight(1f))
        
        Button(
            onClick = { /* Play Logic */ },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ExampleOrange),
            shape = RoundedCornerShape(28.dp)
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Play Track", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun TrackList(tracks: List<Track>, onTrackClick: (Track) -> Unit) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        items(tracks) { track ->
            TrackItem(track, onClick = { onTrackClick(track) })
        }
    }
}

@Composable
fun TrackItem(track: Track, onClick: () -> Unit) {
    Surface(
        color = ExampleSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = track.coverUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp))
            )

            Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
                Text(text = track.title, style = MaterialTheme.typography.titleLarge)
                Text(text = track.artist, style = MaterialTheme.typography.bodyMedium)
            }

            if (track.isLiked) {
                Icon(Icons.Default.Favorite, contentDescription = null, tint = ExampleOrange, modifier = Modifier.size(20.dp))
            }
            
            IconButton(onClick = { /* No-op just for visual */ }) {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play", tint = ExampleOrange, modifier = Modifier.size(32.dp))
            }
        }
    }
}

@Composable
fun LoadingView() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = ExampleOrange)
    }
}

@Composable
fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = message, color = ExampleTextPrimary)
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = ExampleOrange)
        ) {
            Text("Retry")
        }
    }
}
