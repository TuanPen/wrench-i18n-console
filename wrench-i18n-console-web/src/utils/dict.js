// 控制台只保留少量状态字典，使用静态值，避免依赖已移除的字典管理模块
const STATIC_DICTS = {
  sys_normal_disable: [
    { label: '正常', value: '0', elTagType: 'success', elTagClass: '' },
    { label: '停用', value: '1', elTagType: 'danger', elTagClass: '' }
  ],
  sys_user_sex: [
    { label: '男', value: '0', elTagType: '', elTagClass: '' },
    { label: '女', value: '1', elTagType: '', elTagClass: '' },
    { label: '未知', value: '2', elTagType: '', elTagClass: '' }
  ],
  sys_show_hide: [
    { label: '显示', value: '0', elTagType: 'primary', elTagClass: '' },
    { label: '隐藏', value: '1', elTagType: 'danger', elTagClass: '' }
  ],
  sys_common_status: [
    { label: '成功', value: '0', elTagType: 'primary', elTagClass: '' },
    { label: '失败', value: '1', elTagType: 'danger', elTagClass: '' }
  ],
  sys_oper_type: [
    { label: '其它', value: 0, elTagType: 'info', elTagClass: '' },
    { label: '新增', value: 1, elTagType: 'info', elTagClass: '' },
    { label: '修改', value: 2, elTagType: 'info', elTagClass: '' },
    { label: '删除', value: 3, elTagType: 'danger', elTagClass: '' },
    { label: '授权', value: 4, elTagType: 'primary', elTagClass: '' },
    { label: '导出', value: 5, elTagType: 'warning', elTagClass: '' },
    { label: '导入', value: 6, elTagType: 'warning', elTagClass: '' },
    { label: '强退', value: 7, elTagType: 'danger', elTagClass: '' },
    { label: '生成代码', value: 8, elTagType: 'warning', elTagClass: '' },
    { label: '清空数据', value: 9, elTagType: 'danger', elTagClass: '' }
  ]
}

export function useDict(...args) {
  const res = ref({})
  args.forEach(dictType => {
    res.value[dictType] = STATIC_DICTS[dictType] || []
  })
  return toRefs(res.value)
}
