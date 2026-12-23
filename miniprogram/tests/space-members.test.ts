import type { SpaceDetail } from '@/features/space/service'
import { expect, it } from 'vitest'
import { AppResource } from '@/core/generated/app-resources'
import { createAccess } from '@/features/access/access'
import { memberRowsOf } from '@/features/space/members'

const space = (memberType: number): SpaceDetail => ({
  id: '11',
  spaceName: '示范园',
  memberType,
  devices: [],
  rooms: [],
  members: [{ userId: 'owner', memberType: 2 }, { userId: 'admin', memberType: 1 }, { userId: 'member', memberType: 0 }],
})
const actionsOf = (memberType: number, me: string, resources: string[] = [AppResource.spaceMember]) =>
  Object.fromEntries(memberRowsOf(space(memberType), createAccess(resources), me).map(({ id, actions }) => [id, actions.map(({ type, permission }) => `${type}:${permission}`)]))

it('不能对所有者和自己操作', () => {
  expect(actionsOf(2, 'owner')).toEqual({
    owner: [],
    admin: ['unset-admin:granted', 'remove:granted'],
    member: ['set-admin:granted', 'remove:granted'],
  })
})

it('空间身份不够时保留入口', () => {
  expect(actionsOf(1, 'admin')).toEqual({ owner: [], admin: [], member: ['set-admin:needs-owner', 'remove:granted'] })
  expect(actionsOf(0, 'member').admin).toEqual(['unset-admin:needs-owner', 'remove:needs-admin'])
})

it('没有资源权限时不显示', () => {
  expect(actionsOf(2, 'owner', [AppResource.space]).member).toEqual([])
})

it('标出自己和角色', () => {
  const rows = memberRowsOf(space(1), createAccess([]), 'admin')
  expect(rows.map(({ id, role, isMe }) => [id, role, isMe])).toEqual([['owner', 'owner', false], ['admin', 'admin', true], ['member', 'member', false]])
})
