package com.siasun.dianshi.mapviewdemo.ui

import android.os.Bundle
import android.util.Log
import android.view.View
import com.blankj.utilcode.util.ToastUtils
import com.jeremyliao.liveeventbus.LiveEventBus
import com.ngu.lcmtypes.laser_t
import com.ngu.lcmtypes.robot_control_t
import com.siasun.dianshi.ConstantBase
import com.siasun.dianshi.base.BaseMvvmActivity
import com.siasun.dianshi.controller.MainController
import com.siasun.dianshi.framework.ext.onClick
import com.siasun.dianshi.framework.log.LogUtil
import com.siasun.dianshi.mapviewdemo.KEY_AGV_COORDINATE
import com.siasun.dianshi.mapviewdemo.KEY_BOTTOM_CURRENT_POINT_CLOUD
import com.siasun.dianshi.mapviewdemo.KEY_CURRENT_POINT_CLOUD
import com.siasun.dianshi.mapviewdemo.R
import com.siasun.dianshi.mapviewdemo.RunningState
import com.siasun.dianshi.mapviewdemo.TaskState
import com.siasun.dianshi.mapviewdemo.databinding.ActivityVirtualwallBinding
import com.siasun.dianshi.mapviewdemo.viewmodel.ShowMapViewModel
import com.siasun.dianshi.network.constant.KEY_NEY_IP
import com.siasun.dianshi.view.VirtualWallView
import com.siasun.dianshi.view.WorkMode
import com.tencent.mmkv.MMKV

/**
 * 虚拟墙
 *
 * 编辑模式下用「移动 / 拉伸」两个常驻按钮显式切换手势模式：
 * 移动只做整条平移、长度锁定；拉伸只做端点拖拽、另一端固定。
 * 两者严格互斥，不再依赖轻点弹窗和按下位置判定。
 */
class VirtualWallViewActivity : BaseMvvmActivity<ActivityVirtualwallBinding, ShowMapViewModel>() {

    val mapId = 1
    // 临时追踪日志，TAG 固定便于 logcat 过滤
    private val TRACE = "VWallTrace"

    override fun initView(savedInstanceState: Bundle?) {
        MMKV.defaultMMKV().encode(KEY_NEY_IP, "192.168.3.101")

        MainController.init()
        //加载地图
        mBinding.mapView.loadMap(
            ConstantBase.getFilePath(mapId, ConstantBase.PAD_MAP_NAME_PNG),
            ConstantBase.getFilePath(mapId, ConstantBase.PAD_MAP_NAME_YAML)
        ) { success ->
            if (!success) {
                LogUtil.e("地图加载失败")
                ToastUtils.showShort("地图加载失败")
            }
        }

        initListener()
    }

    override fun initData() {
        super.initData()

        //上激光点云
        LiveEventBus.get<laser_t>(KEY_CURRENT_POINT_CLOUD).observe(this) {
            mBinding.mapView.setUpLaserScan(it)
        }

        //下激光点云
        LiveEventBus.get<laser_t>(KEY_BOTTOM_CURRENT_POINT_CLOUD).observe(this) {
            mBinding.mapView.setDownLaserScan(it)
        }

        //接收车体坐标 AGV->PAD
        LiveEventBus.get<robot_control_t>(KEY_AGV_COORDINATE).observe(this) {
            mBinding.mapView.setAgvPose(it)

            //有任务才显示车体位置
            if (RunningState.CURRENT_TASK_STATE == TaskState.HAVE_TASK) {
                mBinding.mapView.setWorkingPath(it.dparams)
            }
        }
        //加载虚拟墙
        Log.i(TRACE, "[${System.currentTimeMillis()}] REQUEST getVirtualWall start mapId=$mapId")
        mViewModel.getVirtualWall(mapId, onComplete = { virtualWall ->
            val layerCnt = virtualWall?.LAYER?.size ?: -1
            val lineCnt = virtualWall?.LAYER?.firstOrNull()?.LINE?.size ?: -1
            Log.i(
                TRACE,
                "[${System.currentTimeMillis()}] CALLBACK getVirtualWall isNull=${virtualWall == null} " +
                    "layers=$layerCnt lines=$lineCnt"
            )
            virtualWall?.let {
                Log.i(TRACE, "[${System.currentTimeMillis()}] CALLBACK -> setVirtualWall from server")
                mBinding.mapView.setVirtualWall(it)
            }
        })
    }

    private fun initListener() {

        mBinding.rgTabType.setOnCheckedChangeListener { _, checkedId ->
            Log.i(
                TRACE,
                "[${System.currentTimeMillis()}] TAB checkedId=${
                    resources.getResourceEntryName(checkedId)
                }"
            )

            when (checkedId) {

                R.id.rb_create -> {
                    // 创建虚拟墙模式
                    mBinding.mapView.setWorkMode(WorkMode.MODE_VIRTUAL_WALL_ADD)
                    // 默认创建普通虚拟墙
                    mBinding.mapView.addVirtualWall(3)
                    mBinding.rgEditGesture.visibility = View.GONE
                }

                R.id.rb_edit -> {
                    // 编辑虚拟墙模式：显示移动/拉伸切换，默认移动
                    mBinding.mapView.setWorkMode(WorkMode.MODE_VIRTUAL_WALL_EDIT)
                    mBinding.rgEditGesture.visibility = View.VISIBLE
                    mBinding.rbGestureMove.isChecked = true
                    mBinding.mapView.mWallView?.setEditGestureMode(VirtualWallView.EditGestureMode.MOVE)
                }

                R.id.rb_delete -> {
                    // 删除虚拟墙模式
                    mBinding.mapView.setWorkMode(WorkMode.MODE_VIRTUAL_WALL_DELETE)
                    mBinding.rgEditGesture.visibility = View.GONE
                }
            }
        }

        // 移动 / 拉伸：模式在按下屏幕前就已确定，避免按下位置判定歧义
        mBinding.rgEditGesture.setOnCheckedChangeListener { _, checkedId ->
            val mode = if (checkedId == R.id.rb_gesture_stretch) {
                VirtualWallView.EditGestureMode.STRETCH
            } else {
                VirtualWallView.EditGestureMode.MOVE
            }
            Log.i(TRACE, "[${System.currentTimeMillis()}] GESTURE_SWITCH -> $mode")
            mBinding.mapView.mWallView?.setEditGestureMode(mode)
        }

        //保存
        mBinding.btnConfirm.onClick {
            Log.d("VirtualWallViewActivity", mBinding.mapView.getVirtualWall().toString())
            val lines = mBinding.mapView.getVirtualWall()?.LAYER?.firstOrNull()?.LINE?.size ?: 0
            Log.i(TRACE, "[${System.currentTimeMillis()}] SAVE clicked lines=$lines")
            mBinding.mapView.getVirtualWall()
                ?.let { it1 ->
                    it1.LAYERSUM = 1
                    mViewModel.saveVirtualWall(mapId, it1)
                }
        }
    }
}
