package com.example.onboardingapp

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentManager
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout

class Dashboard : AppCompatActivity() {
    private lateinit var profileBtn: ImageView
    private lateinit var dashboardViewPager: ViewPager2
    private lateinit var tabLayout: TabLayout
    private lateinit var dashboardViewPagerAdapter: DashboardViewPagerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        dashboardViewPager = findViewById(R.id.dashboard_viewPager)
        tabLayout = findViewById(R.id.tab_layout)
        profileBtn = findViewById(R.id.profile_btn)

        dashboardViewPager.orientation = ViewPager2.ORIENTATION_HORIZONTAL

        val fragmentManager: FragmentManager = supportFragmentManager
        dashboardViewPagerAdapter = DashboardViewPagerAdapter(fragmentManager, lifecycle)

        dashboardViewPager.adapter = dashboardViewPagerAdapter

        tabLayout.addTab(tabLayout.newTab().setText("Volume"))
        tabLayout.addTab(tabLayout.newTab().setText("Revenue"))
        tabLayout.addTab(tabLayout.newTab().setText("Penalties"))

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                dashboardViewPager.currentItem = tab.position
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {}

            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        dashboardViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                tabLayout.getTabAt(position)?.select()
            }
        })

        profileBtn.setOnClickListener {
            val i = Intent(this@Dashboard, Profile::class.java)
            startActivity(i)
        }
    }
}
