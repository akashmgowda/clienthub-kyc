// @vitest-environment jsdom
import { cleanup, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, expect, it, vi } from 'vitest';
import Button from './Button';

afterEach(cleanup);
it('acts as a non-submit button and prevents disabled actions', async () => {
  const clicked = vi.fn();
  const user = userEvent.setup();
  const {rerender}=render(<Button onClick={clicked}>Save</Button>);
  expect(screen.getByRole('button').getAttribute('type')).toBe('button');
  await user.click(screen.getByRole('button'));
  expect(clicked).toHaveBeenCalledTimes(1);
  rerender(<Button disabled onClick={clicked}>Save</Button>);
  await user.click(screen.getByRole('button'));
  expect(clicked).toHaveBeenCalledTimes(1);
});
