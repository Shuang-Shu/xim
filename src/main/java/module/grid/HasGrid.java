package module.grid;
// 对外暴露的通常是 Readable，但 Context 持有的可能是 Writable
public interface HasGrid { GridInterfaces.Writable grid(); }
