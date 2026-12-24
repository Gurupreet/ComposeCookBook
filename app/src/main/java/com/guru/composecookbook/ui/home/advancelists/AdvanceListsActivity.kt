package com.guru.composecookbook.ui.home.advancelists

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.guru.composecookbook.R
import com.guru.composecookbook.carousel.Pager
import com.guru.composecookbook.carousel.PagerState
import com.guru.composecookbook.theme.ComposeCookBookMaterial3Theme
import com.guru.composecookbook.theme.ComposeCookBookTheme
import com.guru.composecookbook.theme.enableThemedEdgeToEdge
import com.guru.composecookbook.ui.home.advancelists.AdvanceListsActivity.Companion.tabs
import com.guru.composecookbook.ui.home.dynamic.DynamicUIActivity

class AdvanceListsActivity : ComponentActivity() {

  private val isDarkTheme: Boolean by lazy {
    intent?.getBooleanExtra(DynamicUIActivity.DARK_THEME, false) ?: false
  }

  @OptIn(ExperimentalMaterial3Api::class)
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableThemedEdgeToEdge(isDarkTheme)
    setContent {
      ComposeCookBookMaterial3Theme(isDarkTheme) {
        // A surface container using the 'background' color from the theme
        Scaffold(
          topBar = {
            TopAppBar(
              title = { Text(text = "Advance Lists(In Progress)") },
              navigationIcon = {
                IconButton(onClick = { onBackPressed() }) {
                  Icon(
                    Icons.Filled.ArrowBack,
                    contentDescription = stringResource(id = R.string.cd_back),
                  )
                }
              },
            )
          }
        ) { paddingValues ->
          AdvanceListContent(modifier = Modifier.padding(paddingValues))
        }
      }
    }
  }

  companion object {
    val tabs = listOf("Shimmers", "Animated Lists", "Swipeable Lists")
    const val DARK_THEME = "darkTheme"

    fun newIntent(context: Context, isDarkTheme: Boolean) =
      Intent(context, AdvanceListsActivity::class.java).apply { putExtra(DARK_THEME, isDarkTheme) }
  }
}

@Composable
fun AdvanceListContent(modifier: Modifier = Modifier) {
  var selectedIndex by remember { mutableStateOf(0) }
  val pagerState: PagerState = run { remember { PagerState(0, 0, tabs.size - 1) } }
  Column(modifier = modifier) {
    // The old M2 ScrollableTabRow(backgroundColor = surface) drew its content and the 2.dp
    // indicator in onSurface (contentColorFor(surface)). M3 defaults its contentColor to
    // primary, so pass contentColor = onSurface and an explicit 2.dp onSurface indicator to
    // match the old look.
    SecondaryScrollableTabRow(
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = MaterialTheme.colorScheme.onSurface,
      selectedTabIndex = selectedIndex,
      edgePadding = 12.dp,
      indicator = {
        TabRowDefaults.SecondaryIndicator(
          Modifier.tabIndicatorOffset(selectedIndex),
          height = 2.dp,
          color = MaterialTheme.colorScheme.onSurface,
        )
      },
    ) {
      tabs.forEachIndexed { index, title ->
        Tab(
          selected = index == selectedIndex,
          onClick = {
            selectedIndex = tabs.indexOf(title)
            pagerState.currentPage = tabs.indexOf(title)
          },
          text = { Text(title) },
        )
      }
    }
    Pager(state = pagerState, modifier = Modifier.weight(1f)) {
      selectedIndex = pagerState.currentPage
      when (commingPage) {
        0 -> ShimmerList()
        1 -> AnimatedLists()
        2 -> SwipeableLists()
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview10() {
  ComposeCookBookTheme {
    // ShimmerList()
  }
}
