package com.example.onboardingapp

import android.content.Intent
import android.os.Bundle
import android.text.Html
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager.widget.ViewPager

class MainActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager
    private lateinit var dotLayout: LinearLayout
    private lateinit var skipBtn: Button
    private lateinit var nextBtn: ImageView

    private lateinit var dots: Array<TextView?>
    private lateinit var viewPagerAdapter: OnboardingViewPagerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        nextBtn = findViewById(R.id.next_btn)
        skipBtn = findViewById(R.id.skip_btn)

        nextBtn.setOnClickListener {
            if (getItem(0) < 2) {
                viewPager.setCurrentItem(getItem(1), true)
            } else {
                val i = Intent(this, Login::class.java)
                startActivity(i)
                finish()
            }
        }
        skipBtn.setOnClickListener {
            val i = Intent(this, Login::class.java)
            startActivity(i)
            finish()
        }

        viewPager = findViewById(R.id.onboard_view_pager)
        dotLayout = findViewById(R.id.dot_layout)

        viewPagerAdapter = OnboardingViewPagerAdapter(this)
        viewPager.adapter = viewPagerAdapter

        setUpIndicator(0)
        viewPager.addOnPageChangeListener(viewListener)
    }

    fun setUpIndicator(position: Int) {
        dots = arrayOfNulls(3)
        dotLayout.removeAllViews()

        for (i in dots.indices) {
            dots[i] = TextView(this).apply {
                text = Html.fromHtml("&#8226", Html.FROM_HTML_MODE_LEGACY)
                textSize = 35f
                setTextColor(resources.getColor(R.color.inactive, theme))
            }
            dotLayout.addView(dots[i])
        }

        dots[position]?.setTextColor(resources.getColor(R.color.active, theme))
    }

    private val viewListener = object : ViewPager.OnPageChangeListener {
        override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {}

        override fun onPageSelected(position: Int) {
            setUpIndicator(position)
        }

        override fun onPageScrollStateChanged(state: Int) {}
    }

    private fun getItem(i: Int): Int {
        return viewPager.currentItem + i
    }
}
