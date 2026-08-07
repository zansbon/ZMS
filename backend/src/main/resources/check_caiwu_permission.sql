-- 查询caiwu用户的权限
-- 先获取caiwu的user_id
SELECT id FROM user WHERE username = 'caiwu';

-- 查询caiwu的所有权限
SELECT 
    up.id,
    up.user_id,
    u.username,
    up.module,
    up.can_view,
    up.can_add,
    up.can_edit,
    up.can_delete
FROM user_permission up
LEFT JOIN user u ON up.user_id = u.id
WHERE u.username = 'caiwu'
ORDER BY up.module;
