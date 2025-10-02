//HistoryFragment
package com.example.tracker_water.Main_Page

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.tracker_water.R
import com.google.android.material.tabs.TabLayout

class HistoryFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_history, container, false)

        val tabLayout = view.findViewById<TabLayout>(R.id.tabHistory)

        tabLayout.addTab(tabLayout.newTab().setText("Today"))
        tabLayout.addTab(tabLayout.newTab().setText("Week"))
        tabLayout.addTab(tabLayout.newTab().setText("Month"))

        // tampilkan fragment default (Today)
        childFragmentManager.beginTransaction()
            .replace(R.id.historyContainer, HistoryTodayFragment())
            .commit()

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                val fragment = when (tab.position) {
                    0 -> HistoryTodayFragment()
                    1 -> HistoryWeekFragment()
                    2 -> HistoryMonthFragment()
                    else -> HistoryTodayFragment()
                }
                childFragmentManager.beginTransaction()
                    .replace(R.id.historyContainer, fragment)
                    .commit()
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        return view
    }
}

