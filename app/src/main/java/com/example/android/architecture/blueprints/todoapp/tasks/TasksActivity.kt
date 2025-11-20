/*
 * Copyright (C) 2019 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.android.architecture.blueprints.todoapp.tasks

import android.app.Activity
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.example.android.architecture.blueprints.todoapp.R
import com.google.android.material.navigation.NavigationView

/**
 * Main activity for the todoapp. Holds the Navigation Host Fragment and the Drawer, Toolbar, etc.
 */
class TasksActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tasks_act)
        setupNavigationDrawer()
        setSupportActionBar(findViewById(R.id.toolbar))

        val navController: NavController = findNavController(R.id.nav_host_fragment)
        appBarConfiguration =
            AppBarConfiguration.Builder(R.id.tasks_fragment_dest, R.id.statistics_fragment_dest)
                .setDrawerLayout(drawerLayout)
                .build()
        setupActionBarWithNavController(navController, appBarConfiguration)
        findViewById<NavigationView>(R.id.nav_view)
            .setupWithNavController(navController)
    }

    override fun onSupportNavigateUp(): Boolean {
        return findNavController(R.id.nav_host_fragment).navigateUp(appBarConfiguration) ||
            super.onSupportNavigateUp()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        Log.d("TasksActivity", "Configuration changed, triggering toolbar reflection")
        
        // 强制刷新Toolbar
        forceRefreshToolbar()
    }

    /**
     * 使用反射强制刷新Toolbar
     * 这会更新Toolbar的内部状态以适应新的配置
     */
    private fun forceRefreshToolbar() {
        try {
            val toolbar = findViewById<Toolbar>(R.id.toolbar)
            
            // 方法1: 反射访问Toolbar的mTitleTextView字段并重新设置
            try {
                val titleTextViewField = Toolbar::class.java.getDeclaredField("mTitleTextView")
                titleTextViewField.isAccessible = true
                val titleTextView = titleTextViewField.get(toolbar)
                
                if (titleTextView != null) {
                    Log.d("TasksActivity", "Toolbar title view found, forcing refresh via reflection")
                    // 重新设置标题以触发更新
                    val currentTitle = toolbar.title
                    toolbar.title = ""
                    toolbar.title = currentTitle
                }
            } catch (e: NoSuchFieldException) {
                Log.w("TasksActivity", "mTitleTextView field not found: ${e.message}")
            }
            
            // 方法2: 反射调用Toolbar的私有方法来更新菜单
            try {
                val ensureMenuMethod = Toolbar::class.java.getDeclaredMethod("ensureMenu")
                ensureMenuMethod.isAccessible = true
                ensureMenuMethod.invoke(toolbar)
                Log.d("TasksActivity", "Called ensureMenu via reflection")
            } catch (e: NoSuchMethodException) {
                Log.w("TasksActivity", "ensureMenu method not found: ${e.message}")
            }
            
            // 方法3: 强制requestLayout和invalidate
            toolbar.requestLayout()
            toolbar.invalidate()
            
            // 方法4: 重新设置ActionBar以确保配置更新
            supportActionBar?.let {
                val title = it.title
                val subtitle = it.subtitle
                val displayOptions = it.displayOptions
                
                // 重新设置以触发更新
                setSupportActionBar(toolbar)
                setupActionBarWithNavController(
                    findNavController(R.id.nav_host_fragment), 
                    appBarConfiguration
                )
                
                Log.d("TasksActivity", "ActionBar refreshed via reflection process")
            }
            
        } catch (e: Exception) {
            Log.e("TasksActivity", "Error during toolbar reflection: ${e.message}", e)
        }
    }

    private fun setupNavigationDrawer() {
        drawerLayout = (findViewById<DrawerLayout>(R.id.drawer_layout))
            .apply {
                setStatusBarBackground(R.color.colorPrimaryDark)
            }
    }
}

// Keys for navigation
const val ADD_EDIT_RESULT_OK = Activity.RESULT_FIRST_USER + 1
const val DELETE_RESULT_OK = Activity.RESULT_FIRST_USER + 2
const val EDIT_RESULT_OK = Activity.RESULT_FIRST_USER + 3
