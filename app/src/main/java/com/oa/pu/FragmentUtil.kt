package com.oa.pu

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity

object FragmentUtil {


    fun addFragmentAndShow(activity: FragmentActivity, fragment: Fragment, layoutId: Int) {
        if (fragment != null && !fragment.isVisible) {
            activity.supportFragmentManager.beginTransaction().replace(layoutId, fragment).show(fragment).commit();
        }
    }

    fun addFragment(activity: FragmentActivity, fragment: Fragment, layoutId: Int) {
        activity.supportFragmentManager.beginTransaction().replace(layoutId, fragment).hide(fragment).commit();
    }

    fun showFragment(activity: FragmentActivity, fragment: Fragment) {
        if (fragment != null && !fragment.isVisible) {
            activity.supportFragmentManager.beginTransaction().show(fragment).commit()
        }
    }

    fun hideFragment(activity: FragmentActivity, fragment: Fragment) {
        activity.supportFragmentManager.beginTransaction().hide(fragment).commit()
    }

    fun removeFragment(activity: FragmentActivity, fragment: Fragment) {
        if (fragment != null && fragment.isVisible) {
            activity.supportFragmentManager.beginTransaction().remove(fragment).commit()
        }
    }
}