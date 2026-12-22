package com.siasun.dianshi.view

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import com.siasun.dianshi.R
import com.siasun.dianshi.databinding.MapViewLegendBinding
import java.lang.ref.WeakReference
import androidx.core.view.isVisible

/**
 * 图例
 */
@SuppressLint("ViewConstructor")
class LegendView(context: Context, attrs: AttributeSet, parent: WeakReference<MapView>) :
    LinearLayout(context) {
    private lateinit var mBinding: MapViewLegendBinding
    private val parentRef: WeakReference<MapView> = parent
    private var onTopViewPathCheckedChangeListener: ((Boolean) -> Unit)? = null

    /**
     * 初始化
     *
     * @param context 上下文
     * @param attrs   attrs
     */
    private fun init(context: Context, attrs: AttributeSet?) {
        val inflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        mBinding = MapViewLegendBinding.inflate(inflater, this, true)
        setCheckboxVisibility(attrs)
    }

    init {
        init(context, attrs)

        mBinding.ivLegend.setOnClickListener {
            if (mBinding.conLegend.isVisible) {
                mBinding.ivLegend.setImageResource(R.drawable.icon_eye_invisible)
                mBinding.conLegend.visibility = GONE
            } else {
                mBinding.ivLegend.setImageResource(R.drawable.icon_eye_visible)
                mBinding.conLegend.visibility = VISIBLE
            }
        }

        // 为每个CheckBox添加点击变化监听器
        // 上激光点云
        mBinding.cbUpLaserPointCloud.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                parentRef.get()?.mUpLaserScanView?.setDrawingEnabled(true) // 启用绘制
            } else {
                parentRef.get()?.mUpLaserScanView?.setDrawingEnabled(false) // 禁用绘制
            }
        }
        //下激光点云
        mBinding.cbLowerLaserPointCloud.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                parentRef.get()?.mDownLaserScanView?.setDrawingEnabled(true) // 启用绘制
            } else {
                parentRef.get()?.mDownLaserScanView?.setDrawingEnabled(false) // 禁用绘制
            }
        }
        //虚拟墙
        mBinding.cbVirtualWall.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                parentRef.get()?.mWallView?.setDrawingEnabled(true) // 启用绘制
            } else {
                parentRef.get()?.mWallView?.setDrawingEnabled(false) // 禁用绘制
            }
        }
        //顶视觉路线
        mBinding.cbTopViewPath.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                parentRef.get()?.mTopViewPathView?.setDrawingEnabled(true) // 启用绘制
            } else {
                parentRef.get()?.mTopViewPathView?.setDrawingEnabled(false) // 禁用绘制
            }
            onTopViewPathCheckedChangeListener?.invoke(isChecked)
        }
        //避让点
        mBinding.cbStations.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                parentRef.get()?.mStationView?.setDrawingEnabled(true) // 启用绘制
            } else {
                parentRef.get()?.mStationView?.setDrawingEnabled(false) // 禁用绘制
            }
        }

        //同层切换点
        mBinding.cbSameSwitchStation.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                parentRef.get()?.mSameSwitchView?.setDrawingEnabled(true) // 启用绘制
            } else {
                parentRef.get()?.mSameSwitchView?.setDrawingEnabled(false) // 启用绘制
            }
        }

        //rfId
        mBinding.cbRfId.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                parentRef.get()?.mRFIDView?.setDrawingEnabled(true) // 启用绘制
            } else {
                parentRef.get()?.mRFIDView?.setDrawingEnabled(false) // 禁用绘制
            }
        }

        mBinding.cbRfId.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                parentRef.get()?.mRFIDView?.setDrawingEnabled(true) // 启用绘制
            } else {
                parentRef.get()?.mRFIDView?.setDrawingEnabled(false) // 禁用绘制
            }
        }
        //上线点
        mBinding.cbOnlinePose.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                parentRef.get()?.mOnlinePoseView?.setDrawingEnabled(true) // 启用绘制
            } else {
                parentRef.get()?.mOnlinePoseView?.setDrawingEnabled(false) // 禁用绘制
            }
        }
        //充电站
        mBinding.cbChargeStation.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                parentRef.get()?.mHomeDockView?.setDrawingEnabled(true) // 启用绘制
            } else {
                parentRef.get()?.mHomeDockView?.setDrawingEnabled(false) // 禁用绘制
            }
        }
        //乘梯点
        mBinding.cbElevator.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                parentRef.get()?.mElevatorView?.setDrawingEnabled(true) // 启用绘制
            } else {
                parentRef.get()?.mElevatorView?.setDrawingEnabled(false) // 禁用绘制
            }
        }
        //定位区域
        mBinding.cbPositingArea.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                parentRef.get()?.mPostingAreasView?.setDrawingEnabled(true) // 启用绘制
            } else {
                parentRef.get()?.mPostingAreasView?.setDrawingEnabled(false) // 禁用绘制
            }
        }

        //清扫区域
        mBinding.cbArea.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                parentRef.get()?.mPolygonEditView?.setDrawingEnabled(true) // 启用绘制
                parentRef.get()?.mSpPolygonEditView?.setDrawingEnabled(true)
            } else {
                parentRef.get()?.mPolygonEditView?.setDrawingEnabled(false) // 禁用绘制
                parentRef.get()?.mSpPolygonEditView?.setDrawingEnabled(false)
            }
        }
        //路径
        mBinding.cbWorldPath.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                parentRef.get()?.mWorldPadView?.setDrawingEnabled(true) // 启用绘制
            } else {
                parentRef.get()?.mWorldPadView?.setDrawingEnabled(false) // 禁用绘制
            }
        }
        //混行区
        mBinding.cbMixArea.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                parentRef.get()?.mMixAreaView?.setDrawingEnabled(true) // 启用绘制
            } else {
                parentRef.get()?.mMixAreaView?.setDrawingEnabled(false) // 禁用绘制
            }
        }
    }

    /**
     * 设置各个CheckBox的显示隐藏
     */
    @SuppressLint("CustomViewStyleable")
    private fun setCheckboxVisibility(attrs: AttributeSet?) {
        attrs?.let {
            val typedArray = context.obtainStyledAttributes(it, R.styleable.MapView)

            // 从XML属性中读取各CheckBox的显示状态
            mBinding.cbUpLaserPointCloud.visibility = if (typedArray.getBoolean(
                    R.styleable.MapView_showUpLaserPointCloud, false
                )
            ) VISIBLE else GONE

            mBinding.cbLowerLaserPointCloud.visibility = if (typedArray.getBoolean(
                    R.styleable.MapView_showLowerLaserPointCloud, false
                )
            ) VISIBLE else GONE


            mBinding.cbVirtualWall.visibility = if (typedArray.getBoolean(
                    R.styleable.MapView_showVirtualWall, false
                )
            ) VISIBLE else GONE

            mBinding.cbTopViewPath.visibility = if (typedArray.getBoolean(
                    R.styleable.MapView_showTopViewPath, false
                )
            ) VISIBLE else GONE

            mBinding.cbStations.visibility =
                if (typedArray.getBoolean(
                        R.styleable.MapView_showStations,
                        false
                    )
                ) VISIBLE else GONE

            mBinding.cbSameSwitchStation.visibility = if (typedArray.getBoolean(
                    R.styleable.MapView_showSameSwitch,
                    false
                )
            ) VISIBLE else GONE

            mBinding.cbOnlinePose.visibility = if (typedArray.getBoolean(
                    R.styleable.MapView_showOnlinePose, false
                )
            ) VISIBLE else GONE

            mBinding.cbChargeStation.visibility = if (typedArray.getBoolean(
                    R.styleable.MapView_showChargeStation, false
                )
            ) VISIBLE else GONE

            mBinding.cbElevator.visibility =
                if (typedArray.getBoolean(
                        R.styleable.MapView_showElevator,
                        false
                    )
                ) VISIBLE else GONE


            mBinding.cbPositingArea.visibility = if (typedArray.getBoolean(
                    R.styleable.MapView_showPositingArea, false
                )
            ) VISIBLE else GONE

            mBinding.cbArea.visibility =
                if (typedArray.getBoolean(R.styleable.MapView_showArea, false)) VISIBLE else GONE

            mBinding.cbWorldPath.visibility = if (typedArray.getBoolean(
                    R.styleable.MapView_showWorldPath, false
                )
            ) VISIBLE else GONE

            mBinding.cbMixArea.visibility =
                if (typedArray.getBoolean(R.styleable.MapView_showMixArea, false)) VISIBLE else GONE


            mBinding.cbRfId.visibility =
                if (typedArray.getBoolean(R.styleable.MapView_showRFID, false)) VISIBLE else GONE
            typedArray.recycle()
        }
    }

    /**
     * 设置上激光点云勾选状态
     */
    fun setUpLaserPointCloudChecked(isChecked: Boolean) {
        mBinding.cbUpLaserPointCloud.isChecked = isChecked
    }

    /**
     * 设置下激光点云勾选状态
     */
    fun setLowerLaserPointCloudChecked(isChecked: Boolean) {
        mBinding.cbLowerLaserPointCloud.isChecked = isChecked
    }

    /**
     * 设置虚拟墙勾选状态
     */
    fun setVirtualWallChecked(isChecked: Boolean) {
        mBinding.cbVirtualWall.isChecked = isChecked
    }

    /**
     * 设置顶视觉路线勾选状态，状态变化时触发已有回调
     */
    fun setTopViewPathChecked(isChecked: Boolean) {
        mBinding.cbTopViewPath.isChecked = isChecked
    }

    /**
     * 设置避让点勾选状态
     */
    fun setStationsChecked(isChecked: Boolean) {
        mBinding.cbStations.isChecked = isChecked
    }

    /**
     * 设置同层切换点勾选状态
     */
    fun setSameSwitchStationChecked(isChecked: Boolean) {
        mBinding.cbSameSwitchStation.isChecked = isChecked
    }

    /**
     * 设置 RFID 勾选状态
     */
    fun setRfIdChecked(isChecked: Boolean) {
        mBinding.cbRfId.isChecked = isChecked
    }

    /**
     * 设置上线点勾选状态
     */
    fun setOnlinePoseChecked(isChecked: Boolean) {
        mBinding.cbOnlinePose.isChecked = isChecked
    }

    /**
     * 设置充电站勾选状态
     */
    fun setChargeStationChecked(isChecked: Boolean) {
        mBinding.cbChargeStation.isChecked = isChecked
    }

    /**
     * 设置乘梯点勾选状态
     */
    fun setElevatorChecked(isChecked: Boolean) {
        mBinding.cbElevator.isChecked = isChecked
    }

    /**
     * 设置定位区域勾选状态
     */
    fun setPositingAreaChecked(isChecked: Boolean) {
        mBinding.cbPositingArea.isChecked = isChecked
    }

    /**
     * 设置清扫区域勾选状态
     */
    fun setAreaChecked(isChecked: Boolean) {
        mBinding.cbArea.isChecked = isChecked
    }

    /**
     * 设置路径勾选状态
     */
    fun setWorldPathChecked(isChecked: Boolean) {
        mBinding.cbWorldPath.isChecked = isChecked
    }

    /**
     * 设置混行区勾选状态
     */
    fun setMixAreaChecked(isChecked: Boolean) {
        mBinding.cbMixArea.isChecked = isChecked
    }

    fun setShowBottomLaser(isShow: Boolean) {
        mBinding.cbLowerLaserPointCloud.isVisible = isShow
        mBinding.cbLowerLaserPointCloud.isChecked = isShow
    }

    fun setLaserPointCloudEnabled(isShow: Boolean) {
        mBinding.cbLowerLaserPointCloud.isChecked = isShow
        mBinding.cbUpLaserPointCloud.isChecked = isShow
    }

    /**
     * 设置顶视觉路线勾选状态变化监听器，传 null 可移除监听
     */
    fun setOnTopViewPathCheckedChangeListener(listener: ((Boolean) -> Unit)?) {
        onTopViewPathCheckedChangeListener = listener
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        // 清理所有监听器，防止内存泄漏
        onTopViewPathCheckedChangeListener = null
        mBinding.cbUpLaserPointCloud.setOnCheckedChangeListener(null)
        mBinding.cbLowerLaserPointCloud.setOnCheckedChangeListener(null)
        mBinding.cbVirtualWall.setOnCheckedChangeListener(null)
        mBinding.cbTopViewPath.setOnCheckedChangeListener(null)
        mBinding.cbStations.setOnCheckedChangeListener(null)
        mBinding.cbSameSwitchStation.setOnClickListener(null)
        mBinding.cbOnlinePose.setOnCheckedChangeListener(null)
        mBinding.cbChargeStation.setOnCheckedChangeListener(null)
        mBinding.cbElevator.setOnCheckedChangeListener(null)
        mBinding.cbPositingArea.setOnCheckedChangeListener(null)
        mBinding.cbRfId.setOnCheckedChangeListener(null)
    }
}
