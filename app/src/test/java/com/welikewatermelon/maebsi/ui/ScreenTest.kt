package com.welikewatermelon.maebsi.ui

import android.graphics.BitmapFactory
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.asImage
import coil3.test.FakeImageLoaderEngine
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.welikewatermelon.maebsi.AppContainer
import com.welikewatermelon.maebsi.data.RecommendationRepository
import com.welikewatermelon.maebsi.model.DayRecord
import com.welikewatermelon.maebsi.model.OutfitCategory
import com.welikewatermelon.maebsi.model.Precipitation
import com.welikewatermelon.maebsi.model.Recommendation
import com.welikewatermelon.maebsi.model.SEOUL
import com.welikewatermelon.maebsi.model.Sky
import com.welikewatermelon.maebsi.model.shortName
import com.welikewatermelon.maebsi.model.spokenName
import com.welikewatermelon.maebsi.testing.FakeRecommendationRepository
import com.welikewatermelon.maebsi.testing.SettingsRule
import com.welikewatermelon.maebsi.testing.sampleRecommendation
import com.welikewatermelon.maebsi.ui.day.OUTFIT_STAGE_TAG
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.IOException
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** 앱을 실제로 눌러 본다. 지나가는 화면마다 app/build/outputs/roborazzi에 사진을 남긴다. */
@OptIn(DelicateCoilApi::class, ExperimentalRoborazziApi::class, ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class AppTest {
    @get:Rule(order = 0)
    val settings = SettingsRule()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<ComponentActivity>()

    protected val today = LocalDate.now(SEOUL)

    @Before
    fun useSamplePhotos() {
        val engine =
            FakeImageLoaderEngine
                .Builder()
                .apply {
                    repeat(LOOK_COUNT) { look ->
                        val stream = checkNotNull(javaClass.classLoader).getResourceAsStream(photoUrl(look))
                        intercept(photoUrl(look), BitmapFactory.decodeStream(stream).asImage())
                    }
                }.build()
        SingletonImageLoader.setUnsafe(
            ImageLoader
                .Builder(compose.activity)
                .components { add(engine) }
                .build(),
        )
    }

    protected fun launch(repository: RecommendationRepository = FakeRecommendationRepository(::day, ::records)) {
        val container =
            object : AppContainer {
                override val recommendationRepository = repository
                override val settingsRepository = settings.repository
            }
        compose.setContent { MaebsiApp(container) }
        compose.waitForIdle()
    }

    protected fun day(
        date: LocalDate,
        category: OutfitCategory = OutfitCategory.MINIMAL,
    ): Recommendation = sampleRecommendation(date, imageUrl = photoUrl(look(date, category)))

    private fun records(
        month: YearMonth,
        category: OutfitCategory,
    ): List<DayRecord> =
        (0L..RECORDED_DAYS)
            .map(today::minusDays)
            .filter { YearMonth.from(it) == month }
            .map {
                val age = ChronoUnit.DAYS.between(it, today).toInt()
                val (sky, precipitation) = WEATHERS[age % WEATHERS.size]
                DayRecord(
                    date = it,
                    temperature = age % 9 - 4,
                    sky = sky,
                    precipitation = precipitation,
                    // 옷 사진이 없는 날도 섞어서 색 동그라미가 보이게 한다.
                    thumbnailUrl = if (age % 11 == 3) null else photoUrl(look(it, category)),
                    colors = sampleRecommendation().outfit.items.map { item -> item.color },
                )
            }

    private fun look(
        date: LocalDate,
        category: OutfitCategory,
    ): Int = (ChronoUnit.DAYS.between(date, today).toInt() + category.ordinal) % LOOK_COUNT

    protected fun capture(name: String) {
        compose.waitForIdle()
        val configuration = compose.activity.resources.configuration
        val screen =
            when {
                configuration.screenWidthDp > configuration.screenHeightDp -> "wide"
                configuration.screenHeightDp < 700 -> "small"
                else -> "regular"
            }
        captureScreenRoboImage("build/outputs/roborazzi/$screen-$name.png")
    }

    private companion object {
        const val LOOK_COUNT = 4
        const val RECORDED_DAYS = 40L
        val WEATHERS =
            listOf(
                Sky.CLEAR to Precipitation.NONE,
                Sky.OVERCAST to Precipitation.SNOW,
                Sky.CLOUDY to Precipitation.NONE,
                Sky.OVERCAST to Precipitation.RAIN,
            )

        fun photoUrl(look: Int) = "outfit-$look.webp"
    }
}

@Config(qualifiers = "w411dp-h891dp-420dpi")
open class ScreenTest : AppTest() {
    private val yesterday = today.minusDays(1)

    @Test
    fun `옷을 밀면 전날로 가고 오늘로를 누르면 돌아온다`() {
        launch()
        compose.onNodeWithText("오늘").assertIsDisplayed()
        capture("main")

        compose.onNodeWithTag(OUTFIT_STAGE_TAG).performTouchInput { swipeRight() }
        compose.onNodeWithText(yesterday.shortName).assertIsDisplayed()
        capture("main-yesterday")

        compose.onNodeWithText("오늘로").performClick()
        compose.onNodeWithTag(OUTFIT_STAGE_TAG).performTouchInput { swipeLeft() }
        compose.onNodeWithText("오늘").assertIsDisplayed()
    }

    @Test
    fun `스타일을 바꾸면 옷이 바뀐다`() {
        launch()
        compose.onNodeWithText("캐주얼").performClick()
        compose.onNodeWithText("캐주얼").assertIsSelected()
        capture("main-casual")
    }

    @Test
    fun `캘린더에서 날짜를 누르면 그날 옷을 보여준다`() {
        launch()
        compose.onNodeWithContentDescription("캘린더 열기").performClick()
        compose.waitUntilAtLeastOneExists(hasContentDescription(today.spokenName))
        listOf("옷" to "outfit", "해" to "sun", "달" to "moon").forEach { (label, name) ->
            compose.onNodeWithText(label).performClick()
            compose.onNodeWithText("그날의 $label").assertIsDisplayed()
            capture("calendar-$name")
        }
        compose.onNodeWithContentDescription(today.spokenName).performClick()
        compose.onNodeWithText("오늘").assertIsDisplayed()
    }

    @Test
    fun `알림 창에서 켜고 시각을 고른다`() {
        launch()
        compose.onNodeWithContentDescription("아침 알림 시간").performClick()
        compose.onNodeWithText("알림을 켜면 아침마다 옷차림을 보내드려요").assertIsDisplayed()
        capture("alarm-off")

        compose.onNodeWithText("아침 알림").performClick()
        compose.waitUntilAtLeastOneExists(hasText("매일 7:00에 미니멀 옷차림을 보내드려요"))
        compose.onNodeWithContentDescription("분").performSemanticsAction(SemanticsActions.SetProgress) { check(it(3f)) }
        compose.waitUntilAtLeastOneExists(hasText("매일 7:15에 미니멀 옷차림을 보내드려요"))
        capture("alarm-on")
        compose.onNodeWithText("완료").performScrollTo().performClick()
        compose.onNodeWithText("아침 알림").assertDoesNotExist()
    }

    @Test
    fun `사진이 없으면 색과 이름으로 보여준다`() {
        launch(FakeRecommendationRepository())
        compose.onNodeWithText("아이보리 터틀넥 니트").assertIsDisplayed()
        capture("no-photo")
    }

    @Test
    fun `오늘 추천이 없으면 준비 중이라고 알려준다`() {
        launch(FakeRecommendationRepository(getDay = { _, _ -> null }))
        compose.onNodeWithText("오늘 옷차림을\n준비하고 있어요").assertIsDisplayed()
        capture("preparing")
    }

    @Test
    fun `불러오지 못하면 다시 시도할 수 있다`() {
        var isOnline = false
        launch(FakeRecommendationRepository(getDay = { date, _ -> if (isOnline) day(date) else throw IOException() }))
        capture("failed")
        isOnline = true
        compose.onNodeWithText("다시 시도").performClick()
        compose.onNodeWithText("다시 시도").assertDoesNotExist()
    }
}

/** 화면이 작은 폰 */
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class SmallScreenTest : ScreenTest()

/** 폰을 가로로 돌렸을 때 */
@Config(qualifiers = "w800dp-h360dp-land-xhdpi")
class WideScreenTest : AppTest() {
    @Test
    fun `가로로 돌려도 옷과 글이 모두 보인다`() {
        launch()
        compose.onNodeWithTag(OUTFIT_STAGE_TAG).assertIsDisplayed()
        compose.onNodeWithText("캐주얼").assertIsDisplayed()
        capture("main")
    }

    @Test
    fun `가로로 돌려도 알림 창을 닫을 수 있다`() {
        launch()
        compose.onNodeWithContentDescription("아침 알림 시간").performClick()
        capture("alarm")
        compose.onNodeWithText("완료").performScrollTo().performClick()
        compose.onNodeWithText("아침 알림").assertDoesNotExist()
    }
}
