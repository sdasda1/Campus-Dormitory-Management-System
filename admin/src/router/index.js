import { createRouter, createWebHashHistory } from 'vue-router'
import Layout from '@/layout/layout'
import { usePermissionStore } from '@/store/permission'

/**
 * 当设置 true 的时候该路由不会在侧边栏出现 如401，login等页面，或者如一些编辑页面/edit/1
 *
 * hidden: true
 *
 * 当你一个路由下面的 children 声明的路由大于1个时，自动会变成嵌套的模式--如组件页面
 * 只有一个时，会将那个子路由当做根路由显示在侧边栏--如引导页面
 * 若你想不管路由下面的 children 声明的个数都显示你的根路由
 * 你可以设置 alwaysShow: true，这样它就会忽略之前定义的规则，一直显示根路由
 *
 * alwaysShow: true
 *
 * 因为路由的设计模式，只能当路由为目录时，才可设置此选项，或者当当前路由只有一个菜单的时候，会自动生成外层目录，如果设置了noRedirect，则不会在breadcrumb中重定向
 *
 * redirect: 'noRedirect'
 *
 * 用于退出登录时清空动态添加的路由信息，路由的name字段必须为路由的文件名，缓存页面时需要
 * 在 3.2.34 或以上的版本中，使用 <script setup> 的单文件组件会自动根据文件名生成对应的 name 选项，无需再页面上手动声明name。
 * name必须和你的文件名保持一致，否则会导致不缓存, 所以文件名不要使用index
 *
 * name:'router-name'
 *
 * meta : {
    设置该路由在侧边栏和面包屑中展示的名字
    title: 'title'

    设置该路由的图标
    icon: 'menu'

    如果设置为true，则不会被 <keep-alive> 缓存(默认 true)
    noCache: true

    如果设置为true，它则会固定在tags-view中(默认 false, 只在经典布局中展示)
    affix: false

    如果设置为false，则不会在breadcrumb面包屑中显示(默认 true，只在经典布局中展示)
    breadcrumb: false

    当路由设置了该属性，则会高亮相对应的侧边栏。
    这在某些场景非常有用，比如：一个文章的列表页路由为：/article/list
    点击文章进入文章详情页，这时候路由为/article/1，但你想在侧边栏高亮文章列表的路由，就可以进行如下设置
    activeMenu: '/example/list'如果设置了path，侧边栏会高亮显示你设置的路径
  }
 */

/**
 * 代表那些不需要动态判断权限的路由，如登录页、404、等通用页面。
 * 没有权限要求的页面
 * 所有角色都可以访问
 */
export const constantRoutes = [
  {
    path: '/login',
    component: () => import('@/views/login/login'),
    hidden: true
  },
  {
    path: '/register',
    component: () => import('@/views/register/index'),
    hidden: true
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    meta: {
      title: '首页',
      icon: 'dashboard'
    },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: {
          title: '系统首页',
          icon: 'dashboard'
        }
      }
    ]
  },
  // 个人信息中心（所有登录用户可访问，不在侧边栏显示）
  {
    path: '/profile',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '',
        name: 'Profile',
        component: () => import('@/views/profile/Profile.vue'),
        meta: {
          title: '个人信息中心'
        }
      }
    ]
  },
  // 404路由必须放在最后，确保动态路由优先匹配
  {
    path: '/:pathMatch(.*)*',
    component: () => import('@/views/error-page/404'),
    hidden: true
  },
]

/**
 * 有权限要求的页面
 * 只有登录用户才可以访问这些页面
 * 所有业务页面都需要登录权限
 * roles: [1, 2, 3] - 1:学生, 2:宿管员, 3:管理员
 */
export const asyncRoutes = [
  // 宿舍楼管理（宿管员和管理员可访问）
  {
    path: '/building',
    component: Layout,
    redirect: '/building/list',
    meta: { title: '宿舍楼管理', icon: 'tree', roles: [2, 3] },
    children: [
      {
        path: 'list',
        name: 'BuildingList',
        component: () => import('@/views/building/BuildingList.vue'),
        meta: { title: '宿舍楼列表', roles: [2, 3] }
      }
    ]
  },
  // 房间管理（宿管员和管理员可访问）
  {
    path: '/room',
    component: Layout,
    redirect: '/room/list',
    meta: { title: '房间管理', icon: 'documentation', roles: [2, 3] },
    children: [
      {
        path: 'list',
        name: 'RoomList',
        component: () => import('@/views/room/RoomList.vue'),
        meta: { title: '房间列表', roles: [2, 3] }
      }
    ]
  },
  // 入住管理
  {
    path: '/checkin',
    component: Layout,
    redirect: '/checkin/list',
    meta: { title: '入住管理', icon: 'peoples', roles: [1, 2, 3] },
    children: [
      {
        path: 'list',
        name: 'CheckInList',
        component: () => import('@/views/checkin/CheckInList.vue'),
        meta: { title: '入住记录', roles: [2, 3] }
      },
      {
        path: 'my',
        name: 'MyCheckIn',
        component: () => import('@/views/checkin/MyCheckIn.vue'),
        meta: { title: '我的入住', roles: [1] }
      }
    ]
  },
  // 报修管理
  {
    path: '/repair',
    component: Layout,
    redirect: '/repair/list',
    meta: { title: '报修管理', icon: 'bug', roles: [1, 2, 3] },
    children: [
      {
        path: 'list',
        name: 'RepairList',
        component: () => import('@/views/repair/RepairList.vue'),
        meta: { title: '报修记录', roles: [2, 3] }
      },
      {
        path: 'my',
        name: 'MyRepair',
        component: () => import('@/views/repair/MyRepair.vue'),
        meta: { title: '我的报修', roles: [1] }
      }
    ]
  },
  // 宿舍评分
  {
    path: '/score',
    component: Layout,
    redirect: '/score/list',
    meta: { title: '宿舍评分', icon: 'star', roles: [1, 2, 3] },
    children: [
      {
        path: 'list',
        name: 'ScoreList',
        component: () => import('@/views/score/ScoreList.vue'),
        meta: { title: '评分记录', roles: [2, 3] }
      },
      {
        path: 'my',
        name: 'MyScore',
        component: () => import('@/views/score/MyScore.vue'),
        meta: { title: '我的评分', roles: [1] }
      }
    ]
  },
  // 换宿申请
  {
    path: '/roomchange',
    component: Layout,
    redirect: '/roomchange/list',
    meta: { title: '换宿申请', icon: 'guide', roles: [1, 2, 3] },
    children: [
      {
        path: 'list',
        name: 'RoomChangeList',
        component: () => import('@/views/roomchange/RoomChangeList.vue'),
        meta: { title: '申请列表', roles: [2, 3] }
      },
      {
        path: 'my',
        name: 'MyRoomChange',
        component: () => import('@/views/roomchange/MyRoomChange.vue'),
        meta: { title: '我的申请', roles: [1] }
      }
    ]
  },
  // 用户管理（管理员专属）
  {
    path: '/user',
    component: Layout,
    redirect: '/user/student',
    meta: { title: '用户管理', icon: 'user', roles: [3] },
    children: [
      {
        path: 'student',
        name: 'StudentList',
        component: () => import('@/views/user/StudentList.vue'),
        meta: { title: '学生信息', roles: [3] }
      },
      {
        path: 'manager',
        name: 'ManagerList',
        component: () => import('@/views/user/ManagerList.vue'),
        meta: { title: '管理者信息', roles: [3] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes: constantRoutes
})

/**
 * @method resetRouter
 */
export const resetRouter = () => {
  const permissionStore = usePermissionStore()

  // 移除所有动态添加的路由
  permissionStore.addRoutes.forEach(route => {
    const { name } = route
    if (name) {
      router.removeRoute(name)
    }
  })

  // 清空权限存储中的路由信息
  permissionStore.resetRoutes()

  // 重置路由添加标记（需要在 permission.js 中访问，这里通过 window 传递）
  if (window.__resetRoutesFlag) {
    window.__resetRoutesFlag()
  }
}

export default router
