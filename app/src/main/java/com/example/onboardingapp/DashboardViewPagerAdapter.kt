package com.example.onboardingapp

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter

class DashboardViewPagerAdapter(fragmentManager: FragmentManager, lifecycle: Lifecycle) :
    FragmentStateAdapter(fragmentManager, lifecycle) {

    override fun createFragment(position: Int): Fragment {
        if (position == 1) {
            return Revenue()
        }
        if (position == 2) {
            return Penalties()
        }
        return Volume()
    }

    override fun getItemCount(): Int {
        return 5
    }

    fun addFragment(fragment: Fragment) {
        // Optional implementation if needed
    }
}
