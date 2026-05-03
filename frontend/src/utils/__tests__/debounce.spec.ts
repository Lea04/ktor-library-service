import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { debounce } from '../debounce';

describe('debounce', () => {
  beforeEach(() => {
    vi.useFakeTimers();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should execute the function only after the specified delay', () => {
    const callback = vi.fn();
    const debouncedFn = debounce(callback, 200);

    debouncedFn();

    // Immediately after the call, the function should not have been executed yet
    expect(callback).not.toHaveBeenCalled();

    // Wait 100ms (not enough yet)
    vi.advanceTimersByTime(100);
    expect(callback).not.toHaveBeenCalled();

    // Wait another 100ms (200ms in total)
    vi.advanceTimersByTime(100);
    expect(callback).toHaveBeenCalledTimes(1);
  });

  it('should cancel previous calls if called again within the delay', () => {
    const callback = vi.fn();
    const debouncedFn = debounce(callback, 200);

    debouncedFn();
    vi.advanceTimersByTime(100);
    
    // Second call before the 200ms have passed
    debouncedFn();
    vi.advanceTimersByTime(150);
    
    // 250ms have passed, but only 150ms since the last call
    expect(callback).not.toHaveBeenCalled();

    // Wait another 50ms
    vi.advanceTimersByTime(50);
    expect(callback).toHaveBeenCalledTimes(1);
  });

  it('should pass the correct arguments to the target function', () => {
    const callback = vi.fn();
    const debouncedFn = debounce(callback, 100);

    debouncedFn('test', 123);
    vi.advanceTimersByTime(100);

    expect(callback).toHaveBeenCalledWith('test', 123);
  });
});
