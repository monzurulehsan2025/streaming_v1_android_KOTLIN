
package com.example.streaming.data

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val genre: String,
    val coverUrl: String,
    val duration: String,
    val stats: String,
    val createdAt: String,
    val isLiked: Boolean = false
)

object MockDataSource {
    fun getTrendingTracks(): List<Track> = listOf(
        Track(
            id = "1",
            title = "Neon Horizon",
            artist = "Example AI • Synthwave",
            genre = "Electronic",
            coverUrl = "https://images.unsplash.com/photo-1614613535308-eb5fbd3d2c17",
            duration = "3:45",
            stats = "2.4M plays",
            createdAt = "2h ago"
        ),
        Track(
            id = "2",
            title = "Acoustic Dreams",
            artist = "Harmony Bot",
            genre = "Folk",
            coverUrl = "https://images.unsplash.com/photo-1510915228340-29c85a43dcfe",
            duration = "2:15",
            stats = "850K plays",
            createdAt = "5h ago"
        ),
        Track(
            id = "3",
            title = "Midnight Jazz",
            artist = "Blue Note Engine",
            genre = "Jazz",
            coverUrl = "https://images.unsplash.com/photo-1511192336575-5a79af67a629",
            duration = "4:20",
            stats = "1.5M plays",
            createdAt = "Yesterday"
        ),
        Track(
            id = "4",
            title = "Cyberpunk Beats",
            artist = "Glitch Master",
            genre = "Lo-fi",
            coverUrl = "https://images.unsplash.com/photo-1550745165-9bc0b252726f",
            duration = "3:10",
            stats = "3.1M plays",
            createdAt = "3d ago"
        ),
        Track(
            id = "5",
            title = "Ocean Waves",
            artist = "Serene AI",
            genre = "Ambient",
            coverUrl = "https://images.unsplash.com/photo-1505118380757-91f5f5632de0",
            duration = "5:00",
            stats = "500K plays",
            createdAt = "1w ago"
        )
    )
}
