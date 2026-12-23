package com.example.onboardingapp

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.viewpager.widget.PagerAdapter

class OnboardingViewPagerAdapter(private val context: Context) : PagerAdapter() {

    private val onboardImages = intArrayOf(
        R.drawable.plane,
        R.drawable.boxes,
        R.drawable.envelope
    )

    private val onBoardTitles = intArrayOf(
        R.string.heading_one,
        R.string.heading_two,
        R.string.heading_three
    )

    private val onBoardDesc = intArrayOf(
        R.string.desc_one,
        R.string.desc_two,
        R.string.desc_three
    )

    override fun getCount(): Int {
        return onBoardTitles.size
    }

    override fun isViewFromObject(view: View, `object`: Any): Boolean {
        return view === `object` as LinearLayout
    }

    override fun instantiateItem(container: ViewGroup, position: Int): Any {
        val layoutInflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val view = layoutInflater.inflate(R.layout.slider_layout, container, false)

        val sliderImage = view.findViewById<ImageView>(R.id.title_image)
        val sliderHeading = view.findViewById<TextView>(R.id.slider_title)
        val sliderDesc = view.findViewById<TextView>(R.id.slider_desc)

        sliderImage.setImageResource(onboardImages[position])
        sliderHeading.setText(onBoardTitles[position])
        sliderDesc.setText(onBoardDesc[position])

        container.addView(view)
        return view
    }

    override fun destroyItem(container: ViewGroup, position: Int, `object`: Any) {
        container.removeView(`object` as LinearLayout)
    }
}
