package com.vfite.football.data.db

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.vfite.football.data.models.NewsCategory
import java.io.File
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals

class MigrationTest {

    @Test
    fun migration1To2KeepsNewsAndSetsNullCategory() = withDatabase(version = 1) { connection ->
        connection.execSQL(
            """
            INSERT INTO news_items (rowId, position, id, title, description, link, imageUrl, pubDateMillis) VALUES
            (1, 0, 593843, 'First', 'Text', 'https://football.ua/italy/593843-a.html', 'a.jpg', 1000),
            (2, 1, NULL, 'Second', '', '', '', NULL)
            """
        )

        MIGRATION_1_2.migrate(connection)

        assertEquals(
            listOf(
                NewsItemEntity(
                    rowId = 1,
                    position = 0,
                    id = 593843,
                    title = "First",
                    description = "Text",
                    link = "https://football.ua/italy/593843-a.html",
                    imageUrl = "a.jpg",
                    pubDateMillis = 1000,
                    category = null
                ),
                NewsItemEntity(
                    rowId = 2,
                    position = 1,
                    id = null,
                    title = "Second",
                    description = "",
                    link = "",
                    imageUrl = "",
                    pubDateMillis = null,
                    category = null
                )
            ),
            connection.newsItems()
        )
    }

    @Test
    fun migration1To2KeepsFeedInfo() = withDatabase(version = 1) { connection ->
        connection.execSQL(
            """
            INSERT INTO feed_info (feed, fetchedAtMillis, requestedDate) VALUES
            ('MATCHES', 2000, '2026-12-18'),
            ('NEWS', 1000, NULL)
            """
        )

        MIGRATION_1_2.migrate(connection)

        assertEquals(
            listOf(
                FeedInfoEntity(feed = Feed.MATCHES, fetchedAtMillis = 2000, requestedDate = LocalDate(2026, 12, 18)),
                FeedInfoEntity(feed = Feed.NEWS, fetchedAtMillis = 1000, requestedDate = null)
            ),
            connection.feedInfo()
        )
    }

    @Test
    fun migration1To2KeepsMatches() = withDatabase(version = 1) { connection ->
        connection.execSQL(
            """
            INSERT INTO match_items VALUES
            (1, 0, 10, 20, 30, 40, 50, 'Tour', '1', '2', '3', '4', 1, 'ended', '2026-12-18', '20:00', 'a.png', 'b.png', 'Home', 'Away', 'Cup')
            """
        )

        MIGRATION_1_2.migrate(connection)

        assertEquals(
            listOf(
                MatchItemEntity(
                    rowId = 1,
                    position = 0,
                    gameId = 10,
                    champId = 20,
                    team1Id = 30,
                    team2Id = 40,
                    tourId = 50,
                    tourName = "Tour",
                    team1Score = "1",
                    team2Score = "2",
                    team1PenaltyScore = "3",
                    team2PenaltyScore = "4",
                    isEnded = 1,
                    statusId = "ended",
                    date = "2026-12-18",
                    time = "20:00",
                    team1ImageUrl = "a.png",
                    team2ImageUrl = "b.png",
                    team1Name = "Home",
                    team2Name = "Away",
                    champName = "Cup"
                )
            ),
            connection.matchItems()
        )
    }

    @Test
    fun migration1To2ProducesExportedSchema() = withDatabase(version = 1) { migrated ->
        withDatabase(version = 2) { expected ->
            MIGRATION_1_2.migrate(migrated)

            TABLES.forEach { table ->
                assertEquals(expected.columns(table), migrated.columns(table), table)
                assertEquals(expected.indexNames(table), migrated.indexNames(table), table)
            }
        }
    }

    private fun SQLiteConnection.newsItems(): List<NewsItemEntity> =
        query("SELECT * FROM news_items ORDER BY position") {
            NewsItemEntity(
                rowId = long("rowId"),
                position = int("position"),
                id = longOrNull("id"),
                title = text("title"),
                description = text("description"),
                link = text("link"),
                imageUrl = text("imageUrl"),
                pubDateMillis = longOrNull("pubDateMillis"),
                category = textOrNull("category")?.let(NewsCategory::valueOf)
            )
        }

    private fun SQLiteConnection.feedInfo(): List<FeedInfoEntity> =
        query("SELECT * FROM feed_info ORDER BY feed") {
            FeedInfoEntity(
                feed = Feed.valueOf(text("feed")),
                fetchedAtMillis = long("fetchedAtMillis"),
                requestedDate = textOrNull("requestedDate")?.let(LocalDate::parse)
            )
        }

    private fun SQLiteConnection.matchItems(): List<MatchItemEntity> =
        query("SELECT * FROM match_items ORDER BY position") {
            MatchItemEntity(
                rowId = long("rowId"),
                position = int("position"),
                gameId = intOrNull("gameId"),
                champId = intOrNull("champId"),
                team1Id = intOrNull("team1Id"),
                team2Id = intOrNull("team2Id"),
                tourId = intOrNull("tourId"),
                tourName = textOrNull("tourName"),
                team1Score = text("team1Score"),
                team2Score = text("team2Score"),
                team1PenaltyScore = textOrNull("team1PenaltyScore"),
                team2PenaltyScore = textOrNull("team2PenaltyScore"),
                isEnded = intOrNull("isEnded"),
                statusId = textOrNull("statusId"),
                date = textOrNull("date"),
                time = text("time"),
                team1ImageUrl = textOrNull("team1ImageUrl"),
                team2ImageUrl = textOrNull("team2ImageUrl"),
                team1Name = textOrNull("team1Name"),
                team2Name = textOrNull("team2Name"),
                champName = textOrNull("champName")
            )
        }

    private data class Column(
        val name: String,
        val type: String,
        val isNotNull: Boolean,
        val defaultValue: String?,
        val primaryKeyPosition: Int
    )

    private fun SQLiteConnection.columns(table: String): List<Column> =
        query("PRAGMA table_info(`$table`)") {
            Column(
                name = text("name"),
                type = text("type"),
                isNotNull = int("notnull") == 1,
                defaultValue = textOrNull("dflt_value"),
                primaryKeyPosition = int("pk")
            )
        }

    private fun SQLiteConnection.indexNames(table: String): List<String> =
        query("PRAGMA index_list(`$table`)") { text("name") }

    private fun withDatabase(version: Int, block: (SQLiteConnection) -> Unit) {
        val connection = BundledSQLiteDriver().open(":memory:")
        try {
            createStatements(version).forEach(connection::execSQL)
            block(connection)
        } finally {
            connection.close()
        }
    }

    private fun createStatements(version: Int): List<String> {
        val schema = File("schemas/${FootballDatabase::class.qualifiedName}/$version.json").readText()
        val entities = Json.parseToJsonElement(schema).jsonObject
            .getValue("database").jsonObject
            .getValue("entities").jsonArray
            .map { it.jsonObject }
        return entities.flatMap { entity ->
            val table = entity.string("tableName")
            val indices = entity["indices"]?.jsonArray.orEmpty().map { it.jsonObject }
            (listOf(entity) + indices).map { it.string("createSql").replace("\${TABLE_NAME}", table) }
        }
    }

    private fun JsonObject.string(key: String): String = getValue(key).jsonPrimitive.content

    private fun <T> SQLiteConnection.query(sql: String, toModel: SQLiteStatement.() -> T): List<T> {
        val statement = prepare(sql)
        try {
            return buildList { while (statement.step()) add(statement.toModel()) }
        } finally {
            statement.close()
        }
    }

    private fun SQLiteStatement.index(column: String): Int =
        getColumnNames().indexOf(column).also { check(it >= 0) { "No column '$column'" } }

    private fun SQLiteStatement.text(column: String): String = getText(index(column))

    private fun SQLiteStatement.textOrNull(column: String): String? =
        index(column).let { if (isNull(it)) null else getText(it) }

    private fun SQLiteStatement.long(column: String): Long = getLong(index(column))

    private fun SQLiteStatement.longOrNull(column: String): Long? =
        index(column).let { if (isNull(it)) null else getLong(it) }

    private fun SQLiteStatement.int(column: String): Int = long(column).toInt()

    private fun SQLiteStatement.intOrNull(column: String): Int? = longOrNull(column)?.toInt()

    private companion object {
        val TABLES = listOf("news_items", "match_items", "feed_info")
    }
}
