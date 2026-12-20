// @vitest-environment jsdom
import { act, renderHook } from '@testing-library/react';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { useDebouncedValue } from './useDebouncedValue';

describe('useDebouncedValue', () => {
  afterEach(()=>vi.useRealTimers());
  it('waits for input to settle and cancels earlier timers', () => {
    vi.useFakeTimers();
    const {result,rerender}=renderHook(({value})=>useDebouncedValue(value,300),{initialProps:{value:''}});
    rerender({value:'a'});
    act(()=>{vi.advanceTimersByTime(200)});
    rerender({value:'ab'});
    act(()=>{vi.advanceTimersByTime(200)});
    expect(result.current).toBe('');
    act(()=>{vi.advanceTimersByTime(100)});
    expect(result.current).toBe('ab');
  });
});
