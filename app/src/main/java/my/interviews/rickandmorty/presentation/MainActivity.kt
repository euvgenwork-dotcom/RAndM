package my.interviews.rickandmorty.presentation

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.github.terrakok.cicerone.NavigatorHolder
import com.github.terrakok.cicerone.Router
import com.github.terrakok.cicerone.androidx.AppNavigator
import my.interviews.rickandmorty.R
import my.interviews.rickandmorty.RickAndMortyApp
import my.interviews.rickandmorty.databinding.ActivityMainBinding
import my.interviews.rickandmorty.presentation.character.characters_list.CharactersListFragment
import my.interviews.rickandmorty.presentation.common.Screens
import javax.inject.Inject


class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var router: Router

    @Inject
    lateinit var navigatorHolder: NavigatorHolder

    private lateinit var binding: ActivityMainBinding
    private val navigator = AppNavigator(this, R.id.container)

    override fun onCreate(savedInstanceState: Bundle?) {
        (application as RickAndMortyApp).appComponent.inject(this)
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (supportFragmentManager.backStackEntryCount > 0) {
                    router.exit()
                } else {
                    finish()
                }
            }
        })

        binding.fabCharacters.setOnClickListener {
            router.navigateTo(Screens.charactersList())
        }

        supportFragmentManager.addOnBackStackChangedListener {
            updateFabVisibility()
        }

        if (savedInstanceState == null) {
            router.newRootScreen(Screens.episodesList())
        }
    }

    override fun onResume() {
        super.onResume()
        navigatorHolder.setNavigator(navigator)
        updateFabVisibility()
    }

    override fun onPause() {
        navigatorHolder.removeNavigator()
        super.onPause()
    }

    private fun getCurrentFragment(): Fragment? =
        supportFragmentManager.findFragmentById(R.id.container)

    private fun updateFabVisibility() {
        val currentFragment = getCurrentFragment()
        binding.fabCharacters.isVisible = currentFragment !is CharactersListFragment
    }
}